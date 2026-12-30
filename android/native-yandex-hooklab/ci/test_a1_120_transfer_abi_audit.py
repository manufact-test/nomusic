#!/usr/bin/env python3
"""Synthetic invariants for the narrow publisher #120 transfer-ABI audit."""
import unittest
from a1_120_transfer_abi_audit import (
    TARGETS, combine_signature_maps, classify_exact_contract,
    classify_source_assignability, DexError
)


def fixture():
    rows={owner:set() for owner in TARGETS}
    rows["LCC2$a;"].add(("for",(),"LCC2;"))
    rows["LCC2;"].update({
        ("if",("LUC2;",),"J"),
        ("close",(),"V"),
        ("new",(),"Landroid/net/Uri;"),
        ("for",(),"Ljava/util/Map;"),
        ("else",("LVJa;",),"V"),
    })
    rows["LvC2;"].add(("read",("[B","I","I"),"I"))
    for name in ("a","b","c","d"):
        rows["LVJa;"].add((name,("LCC2;","LUC2;","Z"),"V"))
    return rows


class Exact120TransferAbiTest(unittest.TestCase):
    def test_exact_contract_recovered_without_invented_event_roles(self):
        actual=classify_exact_contract(fixture())
        self.assertEqual(len(actual["transfer_listener_declared_methods"]),4)
        self.assertFalse(actual["callback_role_order_proven"])
        self.assertFalse(actual["runtime_selected_source_or_decoder_proven"])
        self.assertFalse(actual["source_or_vendor_bytecode_published"])

    def test_all_method_signatures_must_be_exact(self):
        for owner,changed in (
            ("LCC2$a;",("for",(),"LCC2;")),
            ("LCC2;",("if",("LUC2;",),"J")),
            ("LCC2;",("new",(),"Landroid/net/Uri;")),
            ("LCC2;",("for",(),"Ljava/util/Map;")),
            ("LCC2;",("else",("LVJa;",),"V")),
            ("LvC2;",("read",("[B","I","I"),"I")),
        ):
            with self.subTest(owner=owner,changed=changed):
                rows=fixture()
                rows[owner].remove(changed)
                with self.assertRaises(DexError):
                    classify_exact_contract(rows)

    def test_missing_listener_is_fail_closed(self):
        rows=fixture()
        rows["LVJa;"].clear()
        with self.assertRaisesRegex(DexError,"LISTENER"):
            classify_exact_contract(rows)

    def test_anomalous_listener_method_count_rejected(self):
        rows=fixture()
        for i in range(12):
            rows["LVJa;"].add((f"v{i}",("I",),"V"))
        with self.assertRaisesRegex(DexError,"LISTENER_TOO_MANY"):
            classify_exact_contract(rows)

    def test_class_backed_listener_rejects_interface_only_proxy(self):
        profiles={
            "LCC2;":{"is_interface":True,"superclass":"Ljava/lang/Object;",
                      "interfaces":("LvC2;",)},
            "LvC2;":{"is_interface":True,"superclass":"Ljava/lang/Object;",
                       "interfaces":()},
            "LfB0;":{"is_interface":False,"superclass":"Ljava/lang/Object;",
                       "interfaces":("LCC2;",)},
        }
        verdict=classify_source_assignability(profiles)
        self.assertFalse(verdict["cc2_proxy_is_fB0_assignable"])
        self.assertEqual(verdict["source_proxy_transfer_compatible"],
                         "PROXY_CC2_CANNOT_DISPATCH_F_B0_EVENTS")

    def test_interface_compatible_listener_source_path(self):
        profiles={
            "LCC2;":{"is_interface":True,"superclass":"Ljava/lang/Object;",
                      "interfaces":("LvC2;",)},
            "LvC2;":{"is_interface":True,"superclass":"Ljava/lang/Object;",
                       "interfaces":("LfB0;",)},
            "LfB0;":{"is_interface":True,"superclass":"Ljava/lang/Object;",
                       "interfaces":()},
        }
        verdict=classify_source_assignability(profiles)
        self.assertTrue(verdict["cc2_proxy_is_fB0_assignable"])
        self.assertEqual(verdict["source_proxy_transfer_compatible"],
                         "STRUCTURALLY_COMPATIBLE")

    def test_missing_signed_source_type_is_unknown_not_compatible(self):
        profiles={"LCC2;":{"is_interface":True,
                              "superclass":"Ljava/lang/Object;","interfaces":()}}
        verdict=classify_source_assignability(profiles)
        self.assertIsNone(verdict["cc2_proxy_is_fB0_assignable"])
        self.assertEqual(verdict["source_proxy_transfer_compatible"],
                         "UNKNOWN_MISSING_TYPE")

    def test_merge_aggregates_dex_signatures_without_looking_at_code(self):
        rows=fixture()
        left={key:set() for key in TARGETS}
        right={key:set() for key in TARGETS}
        for key in TARGETS:
            left[key].update(sorted(rows[key])[:2])
            right[key].update(rows[key]-left[key])
        self.assertEqual(combine_signature_maps([left,right]),rows)


if __name__=="__main__":
    unittest.main()
