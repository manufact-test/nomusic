#!/usr/bin/env python3
"""Read-only inventory of local Python source required for 8 shipped generated Java classes.
Never copies or publishes code, and does not access vendor files.
"""
from __future__ import annotations
import ast
from pathlib import Path
import json

ROOT=Path(__file__).resolve().parents[2]
SRC=ROOT/"android/native-yandex-hooklab"
CI=SRC/"ci"
GENERATORS=(
 "a1_480_private_exact_cache_factory_target.py",
 "a1_private_mediasession_mediaitem_edge_target.py",
 "a1_private_active_period_source_target.py",
 "a1_private_current_mediaitem_source_target.py",
 "a1_private_player_period_current_target.py",
 "a1_private_live_queue_slot_target.py",
 "a1_private_original_child_item_field_witness.py",
 "lca9_tca_birth_origin.py",
)

def resolve(name: str):
 for root in (CI,SRC):
  path=root/(name.replace(".","/")+".py")
  if path.is_file() and path.is_relative_to(ROOT):
   return path
 return None

def inventory():
 pending=[CI/x for x in GENERATORS]
 found=set()
 while pending:
  path=pending.pop()
  if path in found: continue
  if not path.is_file(): raise RuntimeError(f"GENERATOR_SOURCE_MISSING:{path.name}")
  found.add(path)
  tree=ast.parse(path.read_text(encoding="utf-8"), filename=str(path))
  for node in ast.walk(tree):
   if isinstance(node,ast.Import):
    names=[a.name for a in node.names]
   elif isinstance(node,ast.ImportFrom):
    names=[node.module] if node.module else []
   else: continue
   for name in names:
    if name:
     dest=resolve(name)
     if dest and dest not in found:
      pending.append(dest)
 return sorted(p.relative_to(ROOT).as_posix() for p in found)

if __name__=="__main__":
 names=inventory()
 print(json.dumps({"generator_script_count":len(GENERATORS),"closure_count":len(names),"local_dependencies":names},indent=2))
