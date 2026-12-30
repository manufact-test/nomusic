using System.Text.RegularExpressions;

namespace Celikom.Companion;
public static class SupportDiagnosticVersions
{
    public static string Safe(string? value) => value is not null &&
        Regex.IsMatch(value, @"^(?:[0-9]{1,4}(\.[0-9]{1,4}){1,3}(?:\.r[0-9]{1,12})?|5\.[0-9]{1,4}\.[0-9]{1,3}\.[a-f0-9]{20,64})$",
            RegexOptions.CultureInvariant) ? value : "unknown";
}
