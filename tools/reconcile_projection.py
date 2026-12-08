#!/usr/bin/env python3
"""Re-project the durable append logs into the per-agent projection, verified by read-back.

The projection (``run/stream/projection``) is the file a served feed is read from. The mod's
server writes it as it commits rows; this tool does the same job outside the server, for a tree
whose logs were written by a run that is no longer up (a replay, a recovery, or a checkout whose
server never mounted here). It is a reconciler, not a second source of truth: every row it writes
is read back from the bytes it wrote and compared field by field, and a row that does not read
back as written is stamped ``FAIL`` and refuses the run.

The write rules are the server's own: one document per agent and sequence, one per learning row id
(a second write of the same row is the same document), a verification row for every attempt, and
``verified`` true only on a row that read back equal.

Usage::

    python tools/reconcile_projection.py [--root PATH] [--write] [--json]

Without ``--write`` it reports what it would do and writes nothing.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import sys
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parent.parent
PROJECT = "ala-civ-bots"
LEDGER_PATH = "run/stream/ledger.jsonl"
TRAINING_PATH = "run/world/ensouled/training.jsonl"
PROJECTION = "run/stream/projection"
EVENT_FIELDS = ("agent", "seq", "kind", "outcome", "subject", "digest", "hash", "at")
TRAINING_FIELDS = ("agent", "row_id", "source", "client", "noun", "block_id", "item_id", "skill",
                   "accepted", "tick")


def now() -> str:
    return datetime.now(timezone.utc).isoformat(timespec="microseconds").replace("+00:00", "Z")


def read_jsonl(path: Path) -> list[dict[str, Any]]:
    rows: list[dict[str, Any]] = []
    if not path.exists():
        return rows
    for line in path.read_text(encoding="utf-8", errors="replace").splitlines():
        if not line.strip():
            continue
        try:
            row = json.loads(line)
        except ValueError:
            continue
        if isinstance(row, dict):
            rows.append(row)
    return rows


def write_jsonl(path: Path, rows: list[dict[str, Any]]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    temporary = path.with_suffix(path.suffix + ".tmp")
    with temporary.open("w", encoding="utf-8", newline="\n") as handle:
        for row in rows:
            handle.write(json.dumps(row, sort_keys=True, ensure_ascii=False) + "\n")
        handle.flush()
        os.fsync(handle.fileno())
    temporary.replace(path)


def project(root: Path, write: bool) -> dict[str, Any]:
    ledger = read_jsonl(root / LEDGER_PATH)
    training = read_jsonl(root / TRAINING_PATH)

    events: dict[str, dict[str, Any]] = {}
    for row in ledger:
        agent, seq = row.get("actor"), row.get("seq")
        if not isinstance(agent, str) or not agent or not isinstance(seq, int):
            continue
        identity = f"{PROJECT}:{agent}:{seq}"
        document = dict(row)
        document["_id"] = identity
        document["agent"] = agent
        document["project"] = PROJECT
        document["verified"] = False
        events[identity] = document

    trainings: dict[str, dict[str, Any]] = {}
    for row in training:
        agent = row.get("agent") if isinstance(row.get("agent"), str) and row.get("agent") else "training"
        row_id = row.get("row_id") if isinstance(row.get("row_id"), str) else ""
        if not row_id:
            # The same stable id the server derives: the digest of the row it was written from.
            row_id = "row:" + hashlib.sha256(
                json.dumps(row, sort_keys=True, ensure_ascii=False).encode("utf-8")).hexdigest()
        identity = f"{PROJECT}:{agent}:training:{row_id}"
        document = dict(row)
        document["_id"] = identity
        document["agent"] = agent
        document["row_id"] = row_id
        document["project"] = PROJECT
        document["verified"] = False
        trainings[identity] = document

    verifications: list[dict[str, Any]] = []
    mismatches: list[str] = []
    if write:
        write_jsonl(root / PROJECTION / "events.jsonl", list(events.values()))
        write_jsonl(root / PROJECTION / "training.jsonl", list(trainings.values()))
        # Read back from the files themselves, and compare every declared field.
        read_events = {row["_id"]: row for row in read_jsonl(root / PROJECTION / "events.jsonl")}
        read_training = {row["_id"]: row for row in read_jsonl(root / PROJECTION / "training.jsonl")}
        verified_events: list[dict[str, Any]] = []
        for identity, document in events.items():
            back = read_events.get(identity)
            problems = [field for field in EVENT_FIELDS
                        if back is None or back.get(field) != document.get(field)]
            document["verified"] = not problems
            verified_events.append(document)
            verifications.append({"id": identity, "agent": document["agent"],
                                  "seq": document.get("seq"),
                                  "result": "FAIL" if problems else "PASS",
                                  "mismatches": problems, "at": now()})
            if problems:
                mismatches.append(f"{identity} ({', '.join(problems)})")
        verified_training: list[dict[str, Any]] = []
        for identity, document in trainings.items():
            back = read_training.get(identity)
            problems = [field for field in TRAINING_FIELDS
                        if back is None or back.get(field) != document.get(field)]
            document["verified"] = not problems
            verified_training.append(document)
            verifications.append({"id": identity, "agent": document["agent"],
                                  "row_id": document.get("row_id"), "kind": "training",
                                  "result": "FAIL" if problems else "PASS",
                                  "mismatches": problems, "at": now()})
            if problems:
                mismatches.append(f"{identity} ({', '.join(problems)})")
        write_jsonl(root / PROJECTION / "events.jsonl", verified_events)
        write_jsonl(root / PROJECTION / "training.jsonl", verified_training)
        write_jsonl(root / PROJECTION / "verifications.jsonl", verifications)

    return {"events": len(events), "training": len(trainings), "written": write,
            "mismatches": mismatches[:10], "mismatch_total": len(mismatches)}


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Re-project the append logs, verified by read-back.")
    parser.add_argument("--root", default=str(ROOT), help="project root")
    parser.add_argument("--write", action="store_true", help="write the projection (default: report only)")
    parser.add_argument("--json", action="store_true", help="emit the result as JSON")
    args = parser.parse_args(argv)
    root = Path(args.root).resolve()
    result = project(root, args.write)
    if args.json:
        print(json.dumps(result, indent=1, sort_keys=True))
    else:
        print(f"projection: {result['events']} events, {result['training']} training rows, "
              f"{'written' if result['written'] else 'not written (pass --write)'}")
        for mismatch in result["mismatches"]:
            print(f"  FAIL {mismatch}")
    return 1 if result["mismatch_total"] else 0


if __name__ == "__main__":
    sys.exit(main())
