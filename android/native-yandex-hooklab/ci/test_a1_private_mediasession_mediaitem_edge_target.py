import unittest

import a1_private_mediasession_mediaitem_edge_target as target


class MediaItemSessionProducerTargetTests(unittest.TestCase):
    def test_instance_method_logical_position_includes_this(self):
        self.assertEqual(target.xposed_argument_index(False, 1), 0)

    def test_static_method_logical_position_is_java_argument_index(self):
        self.assertEqual(target.xposed_argument_index(True, 1), 1)

    def test_all_android_multidex_names_are_recognized(self):
        for name in ("classes.dex", "classes2.dex", "classes9.dex",
                     "classes10.dex", "classes100.dex"):
            self.assertTrue(target.is_dex_member(name), name)

    def test_non_dex_and_invalid_dex_names_are_rejected(self):
        for name in ("resources.arsc", "classes1.dex", "classes0.dex",
                     "classesx.dex", "classes10.odex"):
            self.assertFalse(target.is_dex_member(name), name)

    def test_negative_logical_position_rejected(self):
        with self.assertRaisesRegex(ValueError, "MEDIAITEM_LOGICAL_POSITION_INVALID"):
            target.xposed_argument_index(False, -1)

    def test_instance_method_receiver_position_rejected(self):
        with self.assertRaisesRegex(ValueError, "MEDIAITEM_PARAMETER_INDEX_OUT_OF_RANGE"):
            target.mediaitem_parameter(("Lx/Y;", "m", "(Lx/A;)V"), 0, 0)

    def test_instance_mediaitem_formal_maps_to_xposed_argument_zero(self):
        method=("Lx/Y;","m","("+target.TARGET_MEDIAITEM_DESCRIPTOR+"Ljava/lang/String;)V")
        index,descriptor,is_static=target.mediaitem_parameter(method,0,1)
        self.assertEqual(index,0)
        self.assertEqual(descriptor,target.TARGET_MEDIAITEM_DESCRIPTOR)
        self.assertFalse(is_static)

    def test_static_mediaitem_formal_maps_without_receiver_adjustment(self):
        method=("Lx/Y;","m","(Ljava/lang/String;"+target.TARGET_MEDIAITEM_DESCRIPTOR+")V")
        index,descriptor,is_static=target.mediaitem_parameter(method,8,1)
        self.assertEqual(index,1)
        self.assertEqual(descriptor,target.TARGET_MEDIAITEM_DESCRIPTOR)
        self.assertTrue(is_static)

    def test_mediaitem_parameter_descriptor_must_be_signed_type(self):
        with self.assertRaisesRegex(ValueError, "SIGNED_MEDIAITEM_PARAMETER_TYPE_MISMATCH"):
            target.mediaitem_parameter(("Lx/Y;", "m", "(Lx/A;Lx/B;)V"), 0, 1)


if __name__ == "__main__":
    unittest.main()
