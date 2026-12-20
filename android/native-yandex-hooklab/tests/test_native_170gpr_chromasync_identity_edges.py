import unittest

from audit_native_170gpr_chromasync_identity_edges_arm64 import (
    _signed,
    method_selected,
    safe_descriptor,
    safe_type,
    FIELD_OPS,
    _field_role,
)


class ChromaSyncIdentityEdgeTraceTests(unittest.TestCase):
    def test_exact_gdj_period_router_is_selected(self):
        self.assertTrue(method_selected(
            "Lgdj;", "o", "(Lr9j;Lud8;J)Lv1j;", set(), set()
        ))

    def test_exact_lal8_router_is_selected(self):
        self.assertTrue(method_selected(
            "Lal8;", "c", "(Lwzi;)Lt9j;", set(), set()
        ))

    def test_composite_period_selection_methods_are_traced(self):
        for name in ("a", "e"):
            self.assertTrue(method_selected(
                "Ledj;", name, "(Liyc;[Z[Ltuq;[ZJ)J", set(), set()
            ))

    def test_exact_m0_identity_bridge_owners_are_traced(self):
        for owner, name in (
            ("Lg5v;", "b"),
            ("Lvmi;", "m"),
            ("Lwgz;", "D"),
            ("Lnro;", "o"),
            ("Lga4;", "d"),
        ):
            self.assertTrue(method_selected(owner, name, "()V", set(), set()))

    def test_concrete_engine_timeline_identity_path_is_traced(self):
        targets = (
            ("Lfxc;", "W", "()Lh5v;"),
            ("Lfxc;", "K1", "(Lvqm;IZIJIZ)V"),
            ("Lyzt;", "S0", "(Lt9j;)V"),
            ("Lyzt;", "f1", "(Lt9j;JAVA)Lwxo;"),
            ("Lwxo;", "<init>", "(Lt9j;Lfz2;Lp5k;)V"),
            ("Lwxo;", "e", "()Lwzi;"),
            ("Lwxo;", "s", "()Lh5v;"),
            ("Lwxo;", "o", "(Lr9j;Lud8;J)Lv1j;"),
            ("Lfxc;", "S0", "(Lt9j;)V"),
            ("Lfxc;", "E1", "(JAVAIJZ)V"),
            ("Lfxc;", "x1", "(Lvqm;Lh5v;ANDROID)Lvqm;"),
            ("Lfxc;", "w1", "(Lvqm;I)Lvqm;"),
            ("Lq9j;", "c", "(Lwzi;)Lt9j;"),
            ("Lwmi;", "<init>", "(Lt9j;Z)V"),
            ("Lt9j;", "e", "()Lwzi;"),
            ("Lvmi;", "<init>", "(Lwzi;)V"),
            ("Lfxc;", "k1", "(IJAVA)JAVA"),
            ("Lfxc;", "w0", "()I"),
            ("Lfxc;", "t1", "(Lvqm;)I"),
            ("Liaj;", "<init>", "(Lt9j;Z)V"),
            ("Lexc;", "<init>", "(JAVALwmi;)V"),
            ("Lexc;", "a", "()Lh5v;"),
            ("Lavn;", "<init>", "(JAVALbns;)V"),
            ("Lavn;", "m", "(ILg5v;J)Lg5v;"),
            ("Lavn;", "g", "(JAVALd5v;)Ld5v;"),
            ("Lvqm;", "i", "(Lh5v;)Lvqm;"),
            ("Lxkw;", "d", "([IIZZ)I"),
        )
        for owner, name, descriptor in targets:
            with self.subTest(owner=owner, name=name):
                self.assertTrue(method_selected(
                    owner, name, descriptor, set(), set()
                ))

    def test_timeline_implementor_requires_exact_interface_signature(self):
        implementors = {"Lavn;", "Lvmi;"}
        signatures = {
            ("b", "(Ljava/lang/Object;)I"),
            ("l", "(I)Ljava/lang/Object;"),
            ("h", "()I"),
        }
        self.assertTrue(method_selected(
            "Lavn;", "b", "(Ljava/lang/Object;)I", implementors, signatures
        ))
        self.assertFalse(method_selected(
            "Lavn;", "b", "(Ljava/lang/String;)I", implementors, signatures
        ))
        self.assertFalse(method_selected(
            "Lavn;", "toString", "()Ljava/lang/String;", implementors, signatures
        ))

    def test_setter_to_source_wrapper_and_reconstruction_targets_are_traced(self):
        targets = (
            ("Lyzt;", "S0", "(Lt9j;)V"),
            ("Lfxc;", "S0", "(Lt9j;)V"),
            ("Lfxc;", "E1", "(JAVAIJZ)V"),
            ("Lal8;", "c", "(Lwzi;)Lt9j;"),
            ("Lwzi;", "a", "()Lezi;"),
            ("Lezi;", "a", "()Lwzi;"),
            ("Lwmi;", "<init>", "(Lt9j;Z)V"),
            ("Lvmi;", "<init>", "(Lwzi;)V"),
        )
        for owner, name, descriptor in targets:
            with self.subTest(owner=owner, name=name):
                self.assertTrue(method_selected(
                    owner, name, descriptor, set(), set()
                ))

    def test_period_uid_roundtrip_methods_are_traced(self):
        targets = (
            ("Lfxc;", "y1", "(Lh5v;IJ)ANDROID"),
            ("Lfxc;", "x1", "(Lvqm;Lh5v;ANDROID)Lvqm;"),
            ("Lfxc;", "w1", "(Lvqm;I)Lvqm;"),
        )
        for owner, name, descriptor in targets:
            with self.subTest(owner=owner, name=name):
                self.assertTrue(method_selected(
                    owner, name, descriptor, set(), set()
                ))

    def test_nonexistent_composite_timeline_i_method_is_not_selected(self):
        self.assertFalse(method_selected(
            "Lavn;", "i", "(Lg5v;Ld5v;IJ)ANDROID", set(), set()
        ))

    def test_interface_declarations_are_not_required_as_concrete_bodies(self):
        self.assertFalse(method_selected(
            "Lc0n;", "W", "()Lh5v;", set(), set()
        ))
        self.assertFalse(method_selected(
            "Lc0n;", "w0", "()I", set(), set()
        ))

    def test_unrelated_method_is_not_selected(self):
        self.assertFalse(method_selected(
            "Lxq7;", "c", "(Lwzi;)Lt9j;", set(), set()
        ))

    def test_vendor_descriptors_are_redacted_but_media3_contract_remains(self):
        self.assertEqual(safe_type("Lcom/yandex/private/Hidden;"), "OTHER")
        self.assertEqual(
            safe_descriptor("(Lcom/yandex/private/Hidden;Landroidx/media3/datasource/DataSource;)V"),
            "(OTHERMEDIA3)V",
        )
        self.assertNotIn("yandex", safe_descriptor("(Lcom/yandex/private/Hidden;)V"))

    def test_complete_static_field_write_opcode_range(self):
        self.assertIn(0x6C, FIELD_OPS)
        self.assertIn(0x6D, FIELD_OPS)
        self.assertEqual(_field_role(0x6C), "STATIC_WRITE")
        self.assertEqual(_field_role(0x6D), "STATIC_WRITE")

    def test_signed_small_constants(self):
        self.assertEqual(_signed(0xF, 4), -1)
        self.assertEqual(_signed(0x7, 4), 7)
        self.assertEqual(_signed(0xFFFF, 16), -1)


if __name__ == "__main__":
    unittest.main()
