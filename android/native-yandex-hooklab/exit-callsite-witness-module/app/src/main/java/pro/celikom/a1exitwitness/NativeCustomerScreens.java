package pro.celikom.a1exitwitness;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.time.Instant;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Lightweight CELIKOM customer portal inside the existing Yandex clone.
 * UI only; all account and moderation decisions belong to the CELIKOM API.
 * No webview, separate login store, audio player or publisher account access.
 */
final class NativeCustomerScreens {
    interface FilePicker {
        void launch(Activity activity,NativeCustomerUpload.Metadata metadata,
            NativeOwnerControlPlane control);
    }

    private NativeCustomerScreens() {}

    private static boolean alive(Activity activity) {
        return activity!=null && !activity.isFinishing() && !activity.isDestroyed();
    }

    private static int dp(Context context,int amount) {
        return (int)(context.getResources().getDisplayMetrics().density*amount+0.5f);
    }

    private static LinearLayout fields(Activity activity) {
        LinearLayout layout=new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(activity,18),dp(activity,8),
            dp(activity,18),dp(activity,8));
        return layout;
    }

    private static ScrollView scroll(Activity activity,LinearLayout content) {
        ScrollView root=new ScrollView(activity);
        root.setFillViewport(false);
        root.addView(content,new ScrollView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
        return root;
    }

    private static EditText entry(Activity activity,LinearLayout container,
            String hint,int inputType) {
        EditText field=new EditText(activity);
        field.setHint(hint);
        field.setInputType(inputType);
        container.addView(field);
        return field;
    }

    private static TextView description(Activity activity,LinearLayout container,String value) {
        TextView text=new TextView(activity);
        text.setText(value);
        text.setPadding(0,dp(activity,8),0,dp(activity,8));
        container.addView(text);
        return text;
    }

    private static void notice(Activity activity,String title,String message) {
        if(!alive(activity))return;
        new AlertDialog.Builder(activity).setTitle(title).setMessage(message)
            .setPositiveButton("ОК",null).show();
    }

    private static void toast(Activity activity,String message) {
        if(alive(activity))Toast.makeText(activity,message,Toast.LENGTH_LONG).show();
    }

    static void showProfile(Activity activity,NativeOwnerControlPlane control) {
        control.customerGet("auth/me",(json,error)->{
            if(!alive(activity))return;
            if(json==null) {
                notice(activity,"Аккаунт CELIKOM",
                    "Не удалось проверить аккаунт. Проверьте соединение и войдите повторно.");
                return;
            }
            JSONObject user=json.optJSONObject("user");
            String email=user==null?"":user.optString("email","");
            String state=user!=null && "active".equals(user.optString("status"))
                ?"Подключён":"Требуется проверка";
            new AlertDialog.Builder(activity)
                .setTitle("Мой аккаунт CELIKOM")
                .setMessage("Email: "+email+"\nСтатус: "+state+
                    "\n\nЭто тот же аккаунт, что в расширении и версии для компьютера.")
                .setPositiveButton("Готово",null)
                .setNeutralButton("Мои устройства",(d,w)->showSessions(activity,control))
                .show();
        });
    }

    static void showAccess(Activity activity,NativeOwnerControlPlane control) {
        control.customerGet("entitlement",(entitlement,error)->{
            if(!alive(activity))return;
            if(entitlement==null) {
                notice(activity,"Мой доступ","Не удалось получить данные о доступе.");
                return;
            }
            boolean allowed=entitlement.optBoolean("allowed");
            String source=entitlement.optString("source","");
            String reason=entitlement.optString("reason","");
            String status=allowed
                ? ("promo".equals(source)?"Промокод"
                    :"subscription".equals(source)?"Подписка"
                    :"trial".equals(source)?"Пробный период":"Доступ CELIKOM")
                :("trial_not_started".equals(reason)
                    ?"Пробный период ещё не начался"
                    :"email_unverified".equals(reason)?"Подтвердите email"
                    :"service_incident".equals(reason)?"Временная неисправность"
                    :"account_disabled".equals(reason)?"Аккаунт ограничен"
                    :"Доступ сейчас не активен");
            String deadline=entitlement.isNull("valid_until")?""
                :entitlement.optString("valid_until","");
            String expiry=allowed
                ?(deadline.isEmpty()
                    ?("promo".equals(source)?"\nСрок: бессрочно":"")
                    :"\nДействует до: "+localDate(deadline)+" (время устройства)")
                :"";
            new AlertDialog.Builder(activity)
                .setTitle("Доступ CELIKOM")
                .setMessage(status+expiry+
                    "\n\nОплата и продление станут доступны после подключения платёжной системы.")
                .setPositiveButton("Готово",null)
                .setNeutralButton("Подписка",(d,w)->showSubscription(activity,control))
                .show();
        });
    }

    static void showSubscription(Activity activity,NativeOwnerControlPlane control) {
        control.customerGet("subscription",(data,error)->{
            if(!alive(activity))return;
            if(data==null) {
                notice(activity,"Подписка","Онлайн-оплата пока не подключена.");
                return;
            }
            JSONArray subscriptions=data.optJSONArray("subscriptions");
            StringBuilder details=new StringBuilder();
            if(subscriptions!=null) {
                for(int i=0;i<Math.min(5,subscriptions.length());i++) {
                    JSONObject sub=subscriptions.optJSONObject(i);
                    if(sub==null)continue;
                    details.append("\n")
                        .append(sub.optString("plan","Подписка"))
                        .append(" · ").append(sub.optString("status",""));
                    String until=sub.optString("paid_until","");
                    if(!until.isEmpty())details.append(" · до ").append(localDate(until));
                }
            }
            if(details.length()==0)details.append("\nАктивных платных планов нет.");
            String message=data.optString("message","Подключение оплаты готовится");
            notice(activity,"Мои подписки",message+details);
        });
    }

    private static String localDate(String iso) {
        try {
            Date date=Date.from(Instant.parse(iso));
            SimpleDateFormat format=new SimpleDateFormat("dd.MM.yyyy HH:mm",Locale.getDefault());
            format.setTimeZone(TimeZone.getDefault());
            return format.format(date);
        }catch(Exception ignored) {return iso;}
    }

    static void showSessions(Activity activity,NativeOwnerControlPlane control) {
        control.customerGet("auth/sessions",(data,error)->{
            if(!alive(activity))return;
            JSONArray all=data==null?null:data.optJSONArray("sessions");
            if(all==null) {
                notice(activity,"Мои устройства","Не удалось получить список устройств.");
                return;
            }
            final java.util.ArrayList<Long> ids=new java.util.ArrayList<>();
            final java.util.ArrayList<String> labels=new java.util.ArrayList<>();
            for(int i=0;i<Math.min(all.length(),20);i++) {
                JSONObject session=all.optJSONObject(i);
                if(session==null)continue;
                long id=session.optLong("id",0);
                if(id<=0)continue;
                boolean current=session.optBoolean("current");
                ids.add(id);
                labels.add((current?"Это устройство":"Другое устройство")
                    +" · "+localDbDate(session.optString("created_at","")));
            }
            if(labels.isEmpty()){
                notice(activity,"Мои устройства","Активных сессий не найдено.");
                return;
            }
            new AlertDialog.Builder(activity)
                .setTitle("Мои устройства")
                .setMessage("Вы можете завершить другие сессии CELIKOM.")
                .setItems(labels.toArray(new String[0]),(d,which)->{
                    if(which<0 || which>=ids.size())return;
                    JSONObject session=null;
                    for(int i=0;i<all.length();i++) {
                        JSONObject candidate=all.optJSONObject(i);
                        if(candidate!=null && candidate.optLong("id")==ids.get(which)){
                            session=candidate;break;
                        }
                    }
                    if(session==null || session.optBoolean("current")) {
                        notice(activity,"Текущая сессия",
                            "Для выхода из этого аккаунта используйте «Выйти из CELIKOM».");
                        return;
                    }
                    final long revokeId=ids.get(which);
                    new AlertDialog.Builder(activity)
                        .setTitle("Отключить устройство?")
                        .setMessage("Выбранная сессия CELIKOM будет завершена.")
                        .setNegativeButton("Отмена",null)
                        .setPositiveButton("Отключить",(dialog,confirm)->{
                            control.revokeCustomerSession(revokeId,(result,status)->{
                                toast(activity,result!=null
                                    ?"Устройство отключено":"Не удалось отключить устройство");
                            });
                        }).show();
                }).setNegativeButton("Закрыть",null).show();
        });
    }

    private static String localDbDate(String value) {
        return value.length()>=16?value.substring(0,16):value;
    }

    static void showRecovery(Activity activity,NativeOwnerControlPlane control) {
        LinearLayout form=fields(activity);
        description(activity,form,"Введите email CELIKOM. Если аккаунт существует, мы отправим код восстановления.");
        EditText email=entry(activity,form,"Email CELIKOM",
            InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        new AlertDialog.Builder(activity).setTitle("Восстановить пароль")
            .setView(scroll(activity,form))
            .setNegativeButton("Отмена",null)
            .setNeutralButton("У меня уже есть код",(dialog,which)->showReset(activity,control,""))
            .setPositiveButton("Отправить код",(dialog,which)->{
                String address=email.getText().toString().trim();
                control.requestPasswordReset(address,status->{
                    if(!alive(activity))return;
                    if("reset_requested".equals(status)) {
                        toast(activity,"Проверьте почту. Код действует 10 минут.");
                        showReset(activity,control,address);
                    } else notice(activity,"Восстановление",
                        "Не удалось отправить код. Проверьте email и повторите.");
                });
            }).show();
    }

    static void showReset(Activity activity,NativeOwnerControlPlane control,
            String prefilledEmail) {
        LinearLayout form=fields(activity);
        EditText email=entry(activity,form,"Email CELIKOM",
            InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        email.setText(prefilledEmail);
        EditText code=entry(activity,form,"Код из письма (6 цифр)",InputType.TYPE_CLASS_NUMBER);
        EditText password=entry(activity,form,"Новый пароль — минимум 12 символов",
            InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        EditText repeat=entry(activity,form,"Повторите пароль",
            InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        new AlertDialog.Builder(activity).setTitle("Новый пароль")
            .setView(scroll(activity,form))
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Сохранить",(dialog,which)->{
                String secret=password.getText().toString();
                if(!secret.equals(repeat.getText().toString())) {
                    password.setText("");repeat.setText("");
                    notice(activity,"Пароли не совпадают","Введите одинаковые пароли.");
                    return;
                }
                password.setText("");repeat.setText("");
                control.confirmPasswordReset(email.getText().toString().trim(),
                    code.getText().toString(),secret,status->{
                        toast(activity,"password_reset".equals(status)
                            ?"Пароль изменён. Войдите в CELIKOM."
                            :"Не удалось изменить пароль. Проверьте код.");
                    });
            }).show();
    }

    static void showResendVerification(Activity activity,
            NativeOwnerControlPlane control,String originalEmail) {
        LinearLayout form=fields(activity);
        EditText email=entry(activity,form,"Email CELIKOM",
            InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        email.setText(originalEmail);
        EditText password=entry(activity,form,"Пароль аккаунта",
            InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        new AlertDialog.Builder(activity).setTitle("Отправить код повторно")
            .setView(scroll(activity,form))
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Отправить",(d,w)->{
                String secret=password.getText().toString();
                password.setText("");
                control.resendVerification(email.getText().toString(),secret,status->{
                    toast(activity,"verification_resent".equals(status)
                        ?"Код отправлен. Вернитесь к подтверждению email."
                        :"Не удалось отправить код. Проверьте данные.");
                });
            }).show();
    }

    static void showSupport(Activity activity,NativeOwnerControlPlane control) {
        new AlertDialog.Builder(activity).setTitle("Помощь CELIKOM")
            .setItems(new String[]{"Написать в поддержку","Мои обращения"},(d,which)->{
                if(which==0)showSupportForm(activity,control);
                else showTickets(activity,control,1);
            })
            .setNegativeButton("Закрыть",null).show();
    }

    private static void showSupportForm(Activity activity,NativeOwnerControlPlane control) {
        LinearLayout form=fields(activity);
        description(activity,form,
            "Опишите проблему. Не отправляйте пароль, коды из писем и личные данные.");
        EditText message=entry(activity,form,"Сообщение в поддержку",
            InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE
                |InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        message.setMinLines(4);
        new AlertDialog.Builder(activity).setTitle("Написать в CELIKOM")
            .setView(scroll(activity,form))
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Отправить",(d,w)->{
                String body=message.getText().toString();
                control.customerSupport(body,(data,status)->{
                    if(!alive(activity))return;
                    long id=data==null?0:data.optLong("ticket_id",0);
                    if(id>0)notice(activity,"Обращение отправлено",
                        "Заявка #"+id+" создана. Ответ появится в разделе «Мои обращения».");
                    else toast(activity,"rate_limited".equals(status)
                        ?"Слишком много обращений. Повторите позже."
                        :"Не удалось отправить обращение. Проверьте сеть.");
                });
            }).show();
    }

    private static void showTickets(Activity activity,
            NativeOwnerControlPlane control,int page) {
        final String path=page==1?"support":"support?page="+page;
        control.customerGet(path,(data,error)->{
            if(!alive(activity))return;
            JSONArray list=data==null?null:data.optJSONArray("tickets");
            if(list==null) {
                notice(activity,"Мои обращения","Не удалось получить историю обращений.");
                return;
            }
            final java.util.ArrayList<String> labels=new java.util.ArrayList<>();
            final java.util.ArrayList<Long> ids=new java.util.ArrayList<>();
            for(int i=0;i<list.length();i++) {
                JSONObject ticket=list.optJSONObject(i);
                if(ticket==null)continue;
                long id=ticket.optLong("id",0);
                if(id<=0)continue;
                ids.add(id);
                labels.add("#"+id+" · "+("closed".equals(ticket.optString("status"))
                    ?"Закрыто":"Открыто")+" · "+localDbDate(ticket.optString("created_at","")));
            }
            if(data.optBoolean("has_more"))labels.add("Следующая страница");
            if(labels.isEmpty()) {
                notice(activity,"Мои обращения","Вы ещё не обращались в поддержку.");
                return;
            }
            new AlertDialog.Builder(activity).setTitle("Обращения · стр. "+page)
                .setItems(labels.toArray(new String[0]),(d,which)->{
                    if(which==ids.size())showTickets(activity,control,page+1);
                    else if(which>=0 && which<ids.size())
                        showTicket(activity,control,ids.get(which));
                })
                .setNegativeButton("Закрыть",null).show();
        });
    }

    private static void showTicket(Activity activity,
            NativeOwnerControlPlane control,long id) {
        showTicket(activity,control,id,1);
    }

    private static void showTicket(Activity activity,
            NativeOwnerControlPlane control,long id,int page) {
        control.customerGet("support/"+id+"?message_page="+page,(data,status)->{
            if(!alive(activity))return;
            if(data==null) {
                notice(activity,"Обращение","Не удалось загрузить переписку.");
                return;
            }
            StringBuilder body=new StringBuilder();
            JSONArray messages=data.optJSONArray("messages");
            if(messages!=null)for(int i=0;i<messages.length();i++) {
                JSONObject item=messages.optJSONObject(i);
                if(item==null)continue;
                body.append("support".equals(item.optString("author"))?"Поддержка":"Вы")
                    .append(" · ").append(localDbDate(item.optString("created_at")))
                    .append("\n").append(item.optString("body")).append("\n\n");
            }
            AlertDialog.Builder viewer=new AlertDialog.Builder(activity)
                .setTitle("Обращение #"+id+" · стр. "+page)
                .setMessage(body.toString())
                .setPositiveButton("Закрыть",null);
            if(data.optBoolean("has_more"))viewer.setNeutralButton(
                "Ранее",(d,w)->showTicket(activity,control,id,page+1));
            viewer.show();
        });
    }

    static void showTrackStatus(Activity activity,NativeOwnerControlPlane control) {
        LinearLayout form=fields(activity);
        EditText link=entry(activity,form,"Track ID или ссылка Яндекс Музыки",
            InputType.TYPE_CLASS_TEXT);
        new AlertDialog.Builder(activity).setTitle("Статус версии CELIKOM")
            .setView(scroll(activity,form))
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Проверить",(d,w)->{
                String id=NativeYandexTrackLink.trackId(link.getText().toString());
                if(id==null){
                    notice(activity,"Неверная ссылка","Укажите ссылку на песню или её Track ID.");
                    return;
                }
                control.customerGet("tracks/version-status?service=yandex&track_id="+id,
                    (data,error)->{
                        String state=data==null?"":data.optString("status","");
                        notice(activity,"Песня #"+id,
                            "approved".equals(state)?"Версия CELIKOM уже одобрена."
                            :"pending".equals(state)?"Версия ожидает модерации."
                            :"none".equals(state)?"Одобренной версии пока нет."
                            :"Статус недоступен. Попробуйте позже.");
                    });
            }).show();
    }

    static void showUpload(Activity activity,NativeOwnerControlPlane control,
            FilePicker picker) {
        control.customerGet("config",(config,error)->{
            if(!alive(activity))return;
            if(config==null) {
                notice(activity,"Загрузка музыки","Нет связи с сервером CELIKOM.");
                return;
            }
            if(!config.optBoolean("upload_enabled")) {
                notice(activity,"Загрузка музыки",
                    "Приём файлов пока отключён на сервере CELIKOM.");
                return;
            }
            showUploadForm(activity,control,picker);
        });
    }

    private static void showUploadForm(Activity activity,
            NativeOwnerControlPlane control,FilePicker picker) {
        LinearLayout form=fields(activity);
        description(activity,form,
            "Выберите песню Яндекса, введите длительность ОРИГИНАЛА и отправьте MP3. "
            +"Размер — не выше ограничения сервера. "
            +"Файл появится в каталоге только после модерации.");
        EditText link=entry(activity,form,"Ссылка на песню Яндекса / Track ID",
            InputType.TYPE_CLASS_TEXT);
        EditText artist=entry(activity,form,"Исполнитель",InputType.TYPE_CLASS_TEXT);
        EditText title=entry(activity,form,"Название песни",InputType.TYPE_CLASS_TEXT);
        EditText album=entry(activity,form,"Альбом (необязательно)",InputType.TYPE_CLASS_TEXT);
        EditText duration=entry(activity,form,"Длительность оригинала (например 03:42)",
            InputType.TYPE_CLASS_TEXT);
        CheckBox rights=new CheckBox(activity);
        rights.setText("Подтверждаю, что имею право загружать и распространять эту аудиоверсию.");
        form.addView(rights);
        new AlertDialog.Builder(activity).setTitle("Загрузить MP3 в CELIKOM")
            .setView(scroll(activity,form))
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Выбрать MP3",(d,w)->{
                try {
                    NativeCustomerUpload.Metadata metadata=
                        new NativeCustomerUpload.Metadata(link.getText().toString(),
                            artist.getText().toString(),title.getText().toString(),
                            album.getText().toString(),duration.getText().toString(),
                            rights.isChecked());
                    picker.launch(activity,metadata,control);
                }catch(IllegalArgumentException invalid) {
                    notice(activity,"Проверьте данные",
                        "Укажите верную ссылку, длительность оригинала (ММ:СС) "
                        +"и подтвердите права на аудиофайл.");
                }
            }).show();
    }
}
