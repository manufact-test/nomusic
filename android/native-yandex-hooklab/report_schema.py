"""Strict schema helpers for sanitized Android source/renderer trace reports."""
from collections.abc import Mapping


class ReportSchemaError(ValueError):
    """Raised when a sanitized report does not match the emitted schema."""


def focused_trace_summary(focused):
    """Validate the focused-trace fields consumed by CI and return safe counts.

    This deliberately reads only keys emitted by the analyzer. Missing keys or
    wrong types fail closed; optional-looking defaults would hide schema drift.
    """
    if not isinstance(focused, Mapping):
        raise ReportSchemaError("FOCUSED_TRACE_NOT_OBJECT")

    required = {
        "method_overflow": int,
        "callsite_overflow": int,
        "constructor_field_write_overflow": int,
        "methods": list,
        "callsites": list,
        "raw_instruction_traces": list,
        "active_factory": Mapping,
    }
    for key, expected_type in required.items():
        if key not in focused:
            raise ReportSchemaError(f"FOCUSED_TRACE_MISSING_KEY:{key}")
        value = focused[key]
        if expected_type is int:
            if isinstance(value, bool) or not isinstance(value, int) or value < 0:
                raise ReportSchemaError(f"FOCUSED_TRACE_INVALID_TYPE:{key}")
        elif not isinstance(value, expected_type):
            raise ReportSchemaError(f"FOCUSED_TRACE_INVALID_TYPE:{key}")

    active_factory = focused["active_factory"]
    candidate_key = "lyzt_q9j_implementation_candidates"
    if candidate_key not in active_factory:
        raise ReportSchemaError(f"ACTIVE_FACTORY_MISSING_KEY:{candidate_key}")
    candidates = active_factory[candidate_key]
    if not isinstance(candidates, list):
        raise ReportSchemaError(f"ACTIVE_FACTORY_INVALID_TYPE:{candidate_key}")

    return {
        "method_overflow": focused["method_overflow"],
        "callsite_overflow": focused["callsite_overflow"],
        "constructor_field_write_overflow": focused["constructor_field_write_overflow"],
        "method_count": len(focused["methods"]),
        "callsite_count": len(focused["callsites"]),
        "lyzt_q9j_implementation_candidate_count": len(candidates),
        "raw_trace_count": len(focused["raw_instruction_traces"]),
    }
