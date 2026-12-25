using System.Text.RegularExpressions;

namespace Celikom.Companion;

public static class UpdateMessageTypography
{
    public static string Format(string text) => Regex.Replace(text,
        @"\b(в|к|с|у|о|и|а|во|со|об|от|до|за|на|по|из|не|ни|для|без|при) +(?=\S)",
        "$1\u00a0", RegexOptions.IgnoreCase);
}
