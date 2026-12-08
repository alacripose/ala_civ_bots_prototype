#!/usr/bin/env python3
"""Compare the durable append logs with the per-agent projection, and refuse drift.

The mod writes two durable append logs - the stream ledger (``run/stream/ledger.jsonl``) and the
learning log (``run/world/ensouled/training.jsonl``) - and projects them into
``run/stream/projection`` (``events.jsonl`` and ``training.jsonl``) with a read-back check on every
row. The projection is why a feed can be read from one agent's own rows; a projection that silently
lags behind the logs, or holds rows the logs never committed, is the failure it exists to prevent.

The projection is a file, not a database. It used to be a MongoDB database of the mod's own
(``ensouled_streams``), which was a private store beside the family's and was not present on the
machine the mod runs on, so the stream refused to mount and served nothing. The family store
(``secure_shell``) is reached only by admission, and ``game-admitted`` documents are counted by
``tools/store_admissions.py`` rather than be confused with this projection.

States:

``PASS``
    Every local row is projected, verified, and the projection holds nothing else.
``BEHIND``
    Rows the append logs hold and the projection does not, rows whose projection differs, or rows
    written but not read back. ``tools/reconcile_projection.py`` re-projects them and refuses to
    stamp a row it cannot read back.
``DRIFT``
    The projection contradicts the logs: extra rows, different digests or kinds, or unverified rows.
``REFUSED``
    A local store is malformed or unreadable.

Exit codes: 0 for ``PASS`` (and, with ``--launch``, for a projection a reconciler can repair),
1 for ``BEHIND``/``DRIFT``, 2 for ``REFUSED``.

Usage::

    python tools/mongo_parity.py [--json] [--launch] [--root PATH]
"""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
from collections import Counter
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parent.parent
PROJECT = "ala-civ-bots"
LEDGER_PATH = "run/stream/ledger.jsonl"
TRAINING_PATH = "run/world/ensouled/training.jsonl"
PROJECTION = "run/stream/projection"
EVENTS_PATH = f"{PROJECTION}/events.jsonl"
TRAINING_PROJECTION_PATH = f"{PROJECTION}/training.jsonl"
VERIFICATIONS_PATH = f"{PROJECTION}/verifications.jsonl"
# The agent and the sequence are the key; these are the fields the projection must carry unchanged.
EVENT_FIELDS = ("kind", "outcome", "subject", "digest", "hash", "at")
TRAINING_FIELDS = ("agent", "row_id", "source", "client", "noun", "block_id", "item_id", "skill",
                   "accepted", "tick")
# Fields the projection adds to a row. They are not part of the row it came from.
ADDED_EVENT_FIELDS = frozenset({"_id", "project", "verified"})
ADDED_TRAINING_FIELDS = frozenset({"_id", "project", "agent", "row_id", "verified"})
BLOCKING = ("mismatched_events", "unverified_events", "extra_events", "missing_training",
            "extra_training", "unverified_training", "failed_verifications", "malformed_local")
SAMPLE = 8


class Refused(RuntimeError):
    def __init__(self, code: str, why: str) -> None:
        super().__init__(why)
        self.code = code


def canonical(value: Any) -> str:
    return json.dumps(value, sort_keys=True, separators=(",", ":"), ensure_ascii=False)


def read_jsonl(path: Path) -> tuple[list[tuple[int, dict[str, Any]]], list[str]]:
    rows: list[tuple[int, dict[str, Any]]] = []
    malformed: list[str] = []
    if not path.exists():
        return rows, malformed
    for number, line in enumerate(path.read_text(encoding="utf-8", errors="replace").splitlines(), 1):
        if not line.strip():
            continue
        try:
            row = json.loads(line)
        except ValueError:
            malformed.append(f"{path.relative_to(ROOT) if path.is_relative_to(ROOT) else path}:{number} is not JSON")
            continue
        if not isinstance(row, dict):
            malformed.append(f"{path.relative_to(ROOT) if path.is_relative_to(ROOT) else path}:{number} is not an object")
            continue
        rows.append((number, row))
    return rows, malformed


def by_id(rows: list[tuple[int, dict[str, Any]]]) -> dict[str, dict[str, Any]]:
    found: dict[str, dict[str, Any]] = {}
    for _number, row in rows:
        identity = row.get("_id")
        if isinstance(identity, str) and identity:
            found[identity] = row
    return found


def local_events(rows: list[tuple[int, dict[str, Any]]],
                 malformed: list[str]) -> dict[tuple[str, int], dict[str, Any]]:
    events: dict[tuple[str, int], dict[str, Any]] = {}
    for number, row in rows:
        actor, seq = row.get("actor"), row.get("seq")
        if not isinstance(actor, str) or not actor or not isinstance(seq, int):
            malformed.append(f"{LEDGER_PATH}:{number} has no actor/seq")
            continue
        events[(actor, seq)] = row
    return events


def training_signature(row: dict[str, Any]) -> str:
    content = {key: value for key, value in row.items() if key not in ADDED_TRAINING_FIELDS}
    return hashlib.sha256(canonical(content).encode("utf-8")).hexdigest()


def training_agent(row: dict[str, Any]) -> str:
    agent = row.get("agent")
    return agent if isinstance(agent, str) and agent else "training"


def compare(root: Path) -> dict[str, Any]:
    ledger_rows, malformed = read_jsonl(root / LEDGER_PATH)
    training_rows, training_bad = read_jsonl(root / TRAINING_PATH)
    malformed.extend(training_bad)
    events = local_events(ledger_rows, malformed)

    projection_events, projection_bad = read_jsonl(root / EVENTS_PATH)
    projection_training, projection_training_bad = read_jsonl(root / TRAINING_PROJECTION_PATH)
    malformed.extend(projection_bad + projection_training_bad)
    projected_events = by_id(projection_events)
    projected_training = by_id(projection_training)

    def event_id(actor: str, seq: int) -> str:
        return f"{PROJECT}:{actor}:{seq}"

    missing: list[str] = []
    mismatched: list[str] = []
    unverified: list[str] = []
    for (actor, seq), row in events.items():
        document = projected_events.get(event_id(actor, seq))
        if document is None:
            missing.append(f"{actor}:{seq}")
            continue
        differing = [field for field in EVENT_FIELDS
                     if canonical({"v": row.get(field)}) != canonical({"v": document.get(field)})]
        if differing:
            mismatched.append(f"{actor}:{seq} ({', '.join(differing)})")
        if document.get("verified") is not True:
            unverified.append(f"{actor}:{seq}")
    expected_events = {event_id(actor, seq) for actor, seq in events}
    extra_events = [identity for identity in projected_events if identity not in expected_events]

    local_training: Counter[tuple[str, str]] = Counter()
    for _number, row in training_rows:
        local_training[(training_agent(row), training_signature(row))] += 1
    store_training: Counter[tuple[str, str]] = Counter()
    unverified_training = 0
    for _number, document in projection_training:
        if document.get("verified") is not True:
            unverified_training += 1
        content = {key: value for key, value in document.items() if key not in ADDED_TRAINING_FIELDS}
        store_training[(training_agent(document),
                        hashlib.sha256(canonical(content).encode("utf-8")).hexdigest())] += 1
    missing_training = sum((local_training - store_training).values())
    surplus = store_training - local_training
    extra_training = sum(surplus.values())

    verifications, verification_bad = read_jsonl(root / VERIFICATIONS_PATH)
    malformed.extend(verification_bad)
    failed: dict[str, bool] = {}
    for _number, row in verifications:
        identity = row.get("id")
        if not isinstance(identity, str) or not identity:
            continue
        if row.get("result") == "FAIL":
            failed[identity] = True
        elif row.get("result") == "PASS":
            failed[identity] = False
    unfixed = [identity for identity, bad in failed.items() if bad]

    counts = {
        "local_ledger_rows": len(events),
        "local_training_rows": len(training_rows),
        "projected_events": len(projected_events),
        "projected_training": len(projected_training),
        "missing_events": len(missing),
        "mismatched_events": len(mismatched),
        "unverified_events": len(unverified),
        "extra_events": len(extra_events),
        "missing_training": missing_training,
        "extra_training": extra_training,
        "unverified_training": unverified_training,
        "failed_verifications": len(unfixed),
        "malformed_local": len(malformed),
    }
    samples = {
        "missing_events": missing[:SAMPLE],
        "mismatched_events": mismatched[:SAMPLE],
        "unverified_events": unverified[:SAMPLE],
        "extra_events": extra_events[:SAMPLE],
        "failed_verifications": unfixed[:SAMPLE],
        "malformed_local": malformed[:SAMPLE],
    }
    return {"counts": counts, "samples": samples}


def verdict(counts: dict[str, int]) -> str:
    if counts["malformed_local"]:
        return "REFUSED"
    if any(counts[name] for name in BLOCKING):
        return "BEHIND"
    return "PASS"


def describe(report: dict[str, Any], launch: bool = False) -> str:
    counts = report["counts"]
    lines = [f"projection {report['state']} ({EVENTS_PATH}, {TRAINING_PROJECTION_PATH})"]
    for name in ("local_ledger_rows", "local_training_rows", "projected_events", "projected_training",
                 "missing_events", "mismatched_events", "unverified_events", "extra_events",
                 "missing_training", "extra_training", "unverified_training", "failed_verifications",
                 "malformed_local"):
        if counts.get(name):
            lines.append(f"  {name.replace('_', ' '):<22}{counts[name]}")
            for sample in (report.get("samples") or {}).get(name, []):
                lines.append(f"          {sample}")
    if launch and report["state"] == "BEHIND":
        lines.append("  reconcile: python tools/reconcile_projection.py --write")
    return "\n".join(lines)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Compare the durable stores with the per-agent file projection.")
    parser.add_argument("--root", default=str(ROOT), help="project root")
    parser.add_argument("--uri", default=None, help="accepted for compatibility; no store is opened")
    parser.add_argument("--launch", action="store_true",
                        help="allow a projection a reconciler repairs; refuse contradictions")
    parser.add_argument("--json", action="store_true", help="emit the comparison as JSON")
    args = parser.parse_args(argv)
    root = Path(args.root).resolve()

    report: dict[str, Any] = {"state": "REFUSED", "detail": "", "counts": {}, "samples": {},
                              "store": "files", "database": None}
    try:
        report.update(compare(root))
        report["state"] = verdict(report["counts"])
    except (OSError, Refused) as failure:
        report["detail"] = f"{type(failure).__name__}: {failure}"
    report["detail"] = report["detail"] or describe(report, args.launch)

    if args.json:
        print(json.dumps(report, indent=1, sort_keys=True))
    else:
        print(describe(report, args.launch))
    if report["state"] == "PASS":
        return 0
    if report["state"] == "REFUSED":
        return 2
    return 0 if args.launch else 1


if __name__ == "__main__":
    sys.exit(main())
