using System.Drawing;
using System.Windows.Forms;
using Celikom.Companion;

internal static class AccountUiRegressionTests
{
    public static void Run(Action<bool, string> test)
    {
        Exception? failure = null;
        var thread = new Thread(() =>
        {
            try
            {
                using var form = new Form();
                using var input = new TextBox();
                using var field = new PopupInput(input) { Size = new Size(240, 42) };
                field.EnablePasswordReveal();
                field.EnablePasswordReveal();
                form.Controls.Add(field);
                form.Show();
                var eye = field.Controls.OfType<Button>().Single();
                input.Text = "fixture-only-password";
                input.Select(3, 5);
                test(input.UseSystemPasswordChar && eye.AccessibleName == "Показать пароль", "W225 password starts masked with one accessible eye");
                eye.PerformClick();
                test(!input.UseSystemPasswordChar && input.Text == "fixture-only-password" && input.SelectionStart == 3 && input.SelectionLength == 5,
                    "W225 eye reveals exact input without losing selection or changing password");
                test(eye.AccessibleName == "Скрыть пароль" && input.Right < eye.Left, "W225 revealed action is labelled and never overlaps text");
                eye.PerformClick();
                test(input.UseSystemPasswordChar, "W225 eye masks password again");
                eye.PerformClick();
                field.HidePassword();
                test(input.UseSystemPasswordChar, "W225 submit and window deactivation can remask input");
                eye.PerformClick(); input.Clear(); input.Text = "next-account";
                test(input.UseSystemPasswordChar, "W225 clearing password does not reveal the next account input");
                using var label = new Label();
                AccountFeedbackPresentation.Apply(label, AccountFeedbackPresentation.InvalidCredentials, true);
                test(label.ForeColor.ToArgb() == ColorTranslator.FromHtml("#F05A69").ToArgb() && label.Text == "Проверьте email или пароль.",
                    "W225 invalid credentials have exact requested text and error colour");
                AccountFeedbackPresentation.Apply(label, "Код отправлен.", false);
                test(label.ForeColor.ToArgb() == ColorTranslator.FromHtml("#66E0BF").ToArgb(), "W225 success after error restores success colour");
                test(!AccountFeedbackPresentation.Connected.Contains("пробн") && AccountFeedbackPresentation.Connected.Contains("Нажмите «Старт»"),
                    "W225 connected hint applies to trial, subscription and lifetime accounts");
            }
            catch (Exception ex) { failure = ex; }
        });
        thread.SetApartmentState(ApartmentState.STA);
        thread.Start(); thread.Join();
        if (failure is not null) throw new Exception("W225_ACCOUNT_UI_TEST_FAILED", failure);
    }
}
