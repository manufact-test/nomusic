package pro.celikom.a1exitwitness;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

/**
 * Framework-owned fragment handles ACTION_OPEN_DOCUMENT results on Android 9+.
 * No global Activity/Instrumentation hook, hidden system API or Yandex callback
 * interception is involved. Missing/recreated state fails closed.
 */
@SuppressWarnings("deprecation")
public final class NativeCustomerFilePicker extends Fragment {
    private static final String TAG="celikom-own-mp3-picker";
    private static final int PICK_MP3=47;

    interface Selection { void selected(Uri uri); }
    private NativeCustomerUpload.Metadata pendingMetadata;
    private NativeOwnerControlPlane pendingControl;
    private Selection selection;

    /** Public zero-argument constructor is required by Android FragmentManager. */
    public NativeCustomerFilePicker() {}

    static void launch(Activity activity,NativeCustomerUpload.Metadata metadata,
            NativeOwnerControlPlane control) {
        launch(activity,metadata,control,null);
    }

    /** The branded overlay can choose first, then submit explicitly. */
    static void launch(Activity activity,NativeCustomerUpload.Metadata metadata,
            NativeOwnerControlPlane control,Selection callback) {
        if(activity==null || activity.isFinishing() || activity.isDestroyed()
                || metadata==null || control==null) return;
        try {
            FragmentManager fm=activity.getFragmentManager();
            if(fm.findFragmentByTag(TAG)!=null) {
                Toast.makeText(activity,"Выбор файла уже открыт",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            NativeCustomerFilePicker picker=new NativeCustomerFilePicker();
            picker.pendingMetadata=metadata;
            picker.pendingControl=control;
            picker.selection=callback;
            fm.beginTransaction().add(picker,TAG).commitNowAllowingStateLoss();
            Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("audio/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES,
                new String[]{"audio/mpeg","audio/mp3","audio/x-mpeg","audio/mp4","audio/x-m4a"});
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            picker.startActivityForResult(intent,PICK_MP3);
        } catch(Exception failure) {
            Toast.makeText(activity,"Не удалось открыть список файлов",
                Toast.LENGTH_LONG).show();
            try {
                Fragment existing=activity.getFragmentManager().findFragmentByTag(TAG);
                if(existing!=null)activity.getFragmentManager()
                    .beginTransaction().remove(existing).commitAllowingStateLoss();
            } catch(Exception ignored) {}
        }
    }

    @Override public void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode!=PICK_MP3)return;
        Activity activity=getActivity();
        NativeCustomerUpload.Metadata metadata=pendingMetadata;
        NativeOwnerControlPlane control=pendingControl;
        Selection resultHandler=selection;
        pendingMetadata=null;
        pendingControl=null;
        selection=null;
        try {
            if(activity!=null && resultCode==Activity.RESULT_OK && data!=null
                    && data.getData()!=null && "content".equals(data.getData().getScheme())
                    && metadata!=null && control!=null) {
                Uri selected=data.getData();
                if(resultHandler!=null) {
                    resultHandler.selected(selected);
                    return;
                }
                Toast.makeText(activity,"Загружаем версию на модерацию CELIKOM…",
                    Toast.LENGTH_LONG).show();
                control.customerUpload(activity,selected,metadata,(result,status)->{
                    if(activity.isFinishing() || activity.isDestroyed())return;
                    String message=result!=null
                        ?"Файл отправлен на модерацию. После одобрения версия станет доступна."
                        :"upload_too_large".equals(status)?"Файл превышает допустимый размер."
                        :"mp3_required".equals(status)||"invalid_mp3".equals(status)
                            ?"Выберите действительный MP3 или M4A файл."
                        :"uploads_disabled".equals(status)
                            ?"Загрузка сейчас отключена на сервере CELIKOM."
                        :"access_denied".equals(status)
                            ?"Для загрузки нужен действующий доступ CELIKOM."
                        :"track_conflict".equals(status)
                            ?"У этой песни уже есть версия или заявка на модерацию."
                        :"login_required".equals(status)?"Войдите в аккаунт CELIKOM."
                        :"file_permission_denied".equals(status)
                            ?"Не удалось прочитать выбранный файл."
                        :"rate_limited".equals(status)
                            ?"Лимит загрузок исчерпан. Повторите позже."
                        :"Не удалось загрузить аудиофайл. Проверьте сеть и текущую песню.";
                    new AlertDialog.Builder(activity)
                        .setTitle("Загрузка музыки")
                        .setMessage(message)
                        .setPositiveButton("ОК",null)
                        .show();
                });
            }
        }finally {
            if(isAdded())getFragmentManager().beginTransaction()
                .remove(this).commitAllowingStateLoss();
        }
    }

    @Override public void onDestroy() {
        pendingMetadata=null;
        pendingControl=null;
        selection=null;
        super.onDestroy();
    }
}
