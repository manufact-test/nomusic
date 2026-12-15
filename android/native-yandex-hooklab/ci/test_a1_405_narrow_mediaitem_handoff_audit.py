import unittest

import a1_405_narrow_mediaitem_handoff_audit as audit


class NarrowMediaItemHandoffAuditTests(unittest.TestCase):
    def test_exact_shared_metadata_owner_identity_path(self):
        item_field = ("LOf6;", "opaque0", "Lx/Container;")
        nested_field = ("Lx/Container;", "opaque1", "Lx/SessionOwner;")
        self.assertEqual(
            audit.classify_handoff(item_field, nested_field, "Lx/SessionOwner;", 1),
            "EXACT_SHARED_METADATA_OWNER_OBJECT_HANDOFF",
        )

    def test_wrong_mediaitem_field_owner_is_rejected(self):
        item_field = ("Lx/Other;", "opaque0", "Lx/Container;")
        nested_field = ("Lx/Container;", "opaque1", "Lx/SessionOwner;")
        self.assertEqual(
            audit.classify_handoff(item_field, nested_field, "Lx/SessionOwner;", 1),
            "MEDIAITEM_FIELD_OWNER_NOT_PROVEN",
        )

    def test_broken_nested_field_owner_is_rejected(self):
        item_field = ("LOf6;", "opaque0", "Lx/Container;")
        nested_field = ("Lx/Other;", "opaque1", "Lx/SessionOwner;")
        self.assertEqual(
            audit.classify_handoff(item_field, nested_field, "Lx/SessionOwner;", 1),
            "NESTED_FIELD_OWNER_NOT_PROVEN",
        )

    def test_nested_value_must_be_metadata_field_owner_type(self):
        item_field = ("LOf6;", "opaque0", "Lx/Container;")
        nested_field = ("Lx/Container;", "opaque1", "Lx/Other;")
        self.assertEqual(
            audit.classify_handoff(item_field, nested_field, "Lx/SessionOwner;", 1),
            "NESTED_OBJECT_NOT_SHARED_METADATA_OWNER",
        )

    def test_producer_receiver_must_be_exact_this(self):
        item_field = ("LOf6;", "opaque0", "Lx/Container;")
        nested_field = ("Lx/Container;", "opaque1", "Lx/SessionOwner;")
        self.assertEqual(
            audit.classify_handoff(item_field, nested_field, "Lx/SessionOwner;", 0),
            "PRODUCER_THIS_IDENTITY_NOT_PROVEN",
        )


if ( __name__ == "__main__" ):
    unittest.main()
