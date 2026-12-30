#!/usr/bin/env python3
import unittest
from a1_private_exo_factory_graph import product_contract_shape, child_factory_field_count, CHILD_FACTORY_INTERFACE

class ExoFactoryProductContractTests(unittest.TestCase):
    def setUp(self):
        self.relations={
            "Lproduct;":{"Lbase;","LCC2;"},
            "Lbase;":{"Ljava/lang/Object;"},
        }
        self.methods={
            ("Lbase;","if","(LUC2;)J"),
            ("Lbase;","read","([BII)I"),
            ("Lbase;","close","()V"),
        }

    def test_exactly_one_child_factory_field_is_counted(self):
        self.assertEqual(child_factory_field_count(
            [CHILD_FACTORY_INTERFACE,"Ljava/lang/Object;"]),1)

    def test_duplicate_child_factory_fields_are_not_unique(self):
        self.assertEqual(child_factory_field_count(
            [CHILD_FACTORY_INTERFACE,CHILD_FACTORY_INTERFACE]),2)

    def test_missing_child_factory_field_stays_missing(self):
        self.assertEqual(child_factory_field_count(["Ljava/lang/Object;"]),0)

    def test_exact_datasource_contract_can_be_inherited(self):
        result=product_contract_shape("Lproduct;",self.relations,self.methods)
        self.assertTrue(result["inner_product_full_yandex_datasource_contract"])
        self.assertEqual(result["inner_product_open_inheritance_depth"],1)
        self.assertEqual(result["inner_product_read_inheritance_depth"],1)
        self.assertEqual(result["inner_product_close_inheritance_depth"],1)

    def test_missing_open_does_not_promote_product(self):
        methods=set(self.methods)
        methods.remove(("Lbase;","if","(LUC2;)J"))
        result=product_contract_shape("Lproduct;",self.relations,methods)
        self.assertFalse(result["inner_product_full_yandex_datasource_contract"])
        self.assertFalse(result["inner_product_exact_open_method"])

    def test_wrong_interface_does_not_promote_shape_only_methods(self):
        relations={"Lproduct;":{"LCC2$a;"}}
        result=product_contract_shape("Lproduct;",relations,self.methods)
        self.assertFalse(result["inner_product_implements_yandex_datasource"])
        self.assertFalse(result["inner_product_full_yandex_datasource_contract"])

    def test_wrong_method_descriptor_is_rejected(self):
        methods=set(self.methods)
        methods.remove(("Lbase;","if","(LUC2;)J"))
        methods.add(("Lbase;","if","(Ljava/lang/Object;)J"))
        result=product_contract_shape("Lproduct;",self.relations,methods)
        self.assertFalse(result["inner_product_exact_open_method"])

if __name__=="__main__":
    unittest.main()
