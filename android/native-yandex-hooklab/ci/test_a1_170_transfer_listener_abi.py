import unittest
from a1_170_transfer_listener_abi import (
    classify,LISTENER,SIG_COMMON,SIG_BYTES,verified_g73_event_caller_shape
)

class ExactListenerAbiTest(unittest.TestCase):
    def fixtures(self):
        return [
            (LISTENER,"z",SIG_COMMON),
            (LISTENER,"a",SIG_COMMON),
            (LISTENER,"q",SIG_BYTES),
            (LISTENER,"c",SIG_COMMON),
        ]

    def test_exact_shape_without_guessing_semantics(self):
        result=classify(self.fixtures())
        self.assertEqual(result["verdict"],"EXACT_SHAPE_ONLY")
        self.assertEqual(result["three_same_shape_callbacks"],["a","c","z"])
        self.assertEqual(result["bytes_callback"],"q")
        self.assertEqual(result["initializing_callback"],"NOT_PROVEN")
        self.assertEqual(result["start_callback"],"NOT_PROVEN")
        self.assertEqual(result["end_callback"],"NOT_PROVEN")
        self.assertFalse(result["semantic_event_order_proven"])

    def test_extra_method_denied(self):
        result=classify(self.fixtures()+[(LISTENER,"e","()V")])
        self.assertEqual(result["verdict"],"UNPROVEN")

    def test_duplicate_method_denied(self):
        a=self.fixtures()
        result=classify(a[:3]+[a[0]])
        self.assertEqual(result["verdict"],"UNPROVEN")

    def test_wrong_owner_denied(self):
        a=self.fixtures()
        a[1]=("Lother;","a",SIG_COMMON)
        self.assertEqual(classify(a)["verdict"],"UNPROVEN")

    def test_wrong_network_boolean_denied(self):
        a=self.fixtures()
        a[1]=(LISTENER,"a",SIG_COMMON.replace("Z","I"))
        self.assertEqual(classify(a)["verdict"],"UNPROVEN")

    def test_wrong_bytes_count_denied(self):
        a=self.fixtures()
        a[2]=(LISTENER,"q",SIG_BYTES.replace("ZI","ZJ"))
        self.assertEqual(classify(a)["verdict"],"UNPROVEN")

    def test_no_methods_denied(self):
        self.assertEqual(classify([])["verdict"],"UNPROVEN")

    def test_g73_original_caller_shape_without_semantics(self):
        rows=[
            {"caller":"g","caller_descriptor":"(La58;)V",
             "callback":"c","callback_descriptor":SIG_COMMON},
            {"caller":"f","caller_descriptor":"()V",
             "callback":"i","callback_descriptor":SIG_COMMON},
            {"caller":"d","caller_descriptor":"(I)V",
             "callback":"a","callback_descriptor":SIG_BYTES},
            {"caller":"h","caller_descriptor":"(La58;)V",
             "callback":"y","callback_descriptor":SIG_COMMON},
        ]
        self.assertTrue(verified_g73_event_caller_shape(rows))
        self.assertFalse(verified_g73_event_caller_shape(rows[:3]))
        duplicate=rows[:3]+[rows[0]]
        self.assertFalse(verified_g73_event_caller_shape(duplicate))
        changed=list(rows)
        changed[0]={"caller":"g","caller_descriptor":"(La58;)V",
                    "callback":"i","callback_descriptor":SIG_COMMON}
        self.assertFalse(verified_g73_event_caller_shape(changed))

    def test_signed_concrete_source_is_not_interface_subtype(self):
        from a1_170_transfer_listener_abi import _is_assignable
        relations={
            "Lm48;":(0x601,("Ljava/lang/Object;","Lv38;")),
            "Lg73;":(0x401,("Ljava/lang/Object;","Lm48;")),
            "Lkg8;":(0x1,("Ljava/lang/Object;","Lm48;")),
        }
        self.assertFalse(_is_assignable(relations,"Lm48;","Lg73;"))
        self.assertTrue(_is_assignable(relations,"Lg73;","Lm48;"))
        self.assertTrue(_is_assignable(relations,"Lkg8;","Lm48;"))
        self.assertFalse(_is_assignable(relations,"Lkg8;","Lg73;"))

if __name__=="__main__":
    unittest.main()
