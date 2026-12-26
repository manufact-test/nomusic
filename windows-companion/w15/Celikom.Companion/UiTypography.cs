using System.Diagnostics.CodeAnalysis;
using System.Text.RegularExpressions;
using System.Windows.Forms;

namespace Celikom.Companion;

public static class UiTypography
{
    public static string Format(string? text) => Regex.Replace(text ?? "",
        @"\b(а|и|или|что|как|в|во|к|ко|с|со|у|о|об|обо|от|до|за|из|на|по|не|ни|но|да|же|ли|бы|для|без|при|над|под)[ \u00a0]+(?=\S)",
        "$1\u00a0", RegexOptions.IgnoreCase | RegexOptions.CultureInvariant);
}

public sealed class TypographyLabel : Label
{
    [AllowNull]
    [System.ComponentModel.DefaultValue("")]
    public override string Text
    {
        get => base.Text;
        set => base.Text = UiTypography.Format(value);
    }
}
