import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from report_schema import ReportSchemaError, focused_trace_summary


class FocusedTraceReportSchemaTests(unittest.TestCase):
    def setUp(self):
        self.focused = {
            "method_overflow": 0,
            "callsite_overflow": 0,
            "constructor_field_write_overflow": 0,
            "methods": [{"method": {"owner": "Lwmi;"}}],
            "callsites": [{}, {}],
            "raw_instruction_traces": [{}],
            "active_factory": {
                "lyzt_q9j_implementation_candidates": [{"owner": "Lal8;"}, {"owner": "Lwmi;"}]
            },
        }

    def test_current_schema_is_accepted_without_dynamic_owners(self):
        self.assertNotIn("dynamic_owners", self.focused)
        summary = focused_trace_summary(self.focused)
        self.assertEqual(summary, {
            "method_overflow": 0,
            "callsite_overflow": 0,
            "constructor_field_write_overflow": 0,
            "method_count": 1,
            "callsite_count": 2,
            "lyzt_q9j_implementation_candidate_count": 2,
            "raw_trace_count": 1,
        })

    def test_missing_emitted_schema_key_fails_closed(self):
        del self.focused["active_factory"]["lyzt_q9j_implementation_candidates"]
        with self.assertRaisesRegex(ReportSchemaError, "ACTIVE_FACTORY_MISSING_KEY"):
            focused_trace_summary(self.focused)

    def test_wrong_emitted_schema_type_fails_closed(self):
        self.focused["raw_instruction_traces"] = 8
        with self.assertRaisesRegex(ReportSchemaError, "FOCUSED_TRACE_INVALID_TYPE"):
            focused_trace_summary(self.focused)

    def test_boolean_is_not_accepted_as_numeric_overflow_count(self):
        self.focused["method_overflow"] = False
        with self.assertRaisesRegex(ReportSchemaError, "FOCUSED_TRACE_INVALID_TYPE"):
            focused_trace_summary(self.focused)


if __name__ == "__main__":
    unittest.main()
