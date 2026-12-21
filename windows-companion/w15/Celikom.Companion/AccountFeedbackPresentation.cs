using System.Drawing;
using System.Windows.Forms;

namespace Celikom.Companion;

public static class AccountFeedbackPresentation
{
    public const string InvalidCredentials = "Проверьте email или пароль.";
    public const string Connected = "Аккаунт подключён. Нажмите «Старт», чтобы включить CELIKOM.";
    public static void Apply(Label label, string message, bool error)
    {
        label.Text = message;
        label.ForeColor = ColorTranslator.FromHtml(error ? "#F05A69" : "#66E0BF");
    }
}

