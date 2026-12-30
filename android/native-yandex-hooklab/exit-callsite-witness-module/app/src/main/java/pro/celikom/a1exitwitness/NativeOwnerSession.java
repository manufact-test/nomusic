package pro.celikom.a1exitwitness;
import android.content.*;
import android.security.keystore.*;
import android.util.Base64;
import org.json.*;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
/** App-private encrypted session; passwords are never persisted. */
final class NativeOwnerSession {
 JSONObject cached;final Context context;static final String ALIAS="celikom.a1.owner.session.v1";
 NativeOwnerSession(Context c){context=c.getApplicationContext();}
 static void rememberSuggestionReceiptAccount(Context c,JSONObject account){if(c==null)return;Context app=c.getApplicationContext();JSONObject user=account==null?null:account.optJSONObject("user");long userId=user==null?0L:user.optLong("id",0L);String scope=NativeSuggestionReceiptScope.fromUserId(userId);SharedPreferences p=app.getSharedPreferences("celikom-a1-owner-session",0);SharedPreferences.Editor e=p.edit();if(scope==null)e.remove("suggestion_receipt_account_scope");else e.putString("suggestion_receipt_account_scope",scope);e.commit();}
 static String suggestionReceiptAccountScope(Context c){if(c==null)return null;String scope=c.getApplicationContext().getSharedPreferences("celikom-a1-owner-session",0).getString("suggestion_receipt_account_scope","");return scope==null||scope.isEmpty()?null:scope;}
 static void clearSuggestionReceiptAccountScope(Context c){if(c!=null)c.getApplicationContext().getSharedPreferences("celikom-a1-owner-session",0).edit().remove("suggestion_receipt_account_scope").commit();}
 static String[] suggestionReceiptLegacyScopes(Context c){String scope=suggestionReceiptAccountScope(c);if(scope==null)return new String[0];String value=c.getApplicationContext().getSharedPreferences("celikom-a1-owner-session",0).getString("suggestion_receipt_legacy_scopes_"+scope,"");return value==null||value.isEmpty()?new String[0]:value.split(",");}
 private static void rememberLegacyScope(SharedPreferences p,String accountScope,String encrypted){String legacy=NativeSuggestionReceiptScope.fromSessionCiphertext(encrypted);if(accountScope==null||accountScope.isEmpty()||legacy==null)return;String key="suggestion_receipt_legacy_scopes_"+accountScope;java.util.LinkedHashSet<String> scopes=new java.util.LinkedHashSet<>();String existing=p.getString(key,"");if(existing!=null&&!existing.isEmpty())for(String item:existing.split(","))if(item.matches("[0-9a-f]{64}"))scopes.add(item);scopes.add(legacy);while(scopes.size()>16){java.util.Iterator<String> it=scopes.iterator();if(it.hasNext()){it.next();it.remove();}}StringBuilder joined=new StringBuilder();for(String item:scopes){if(joined.length()>0)joined.append(",");joined.append(item);}p.edit().putString(key,joined.toString()).commit();}
 String installation(){SharedPreferences p=context.getSharedPreferences("celikom-a1-owner-session",0);String id=p.getString("installation","");if(id.isEmpty()){id=UUID.randomUUID().toString();p.edit().putString("installation",id).commit();}return id;}
 javax.crypto.SecretKey key()throws Exception {KeyStore k=KeyStore.getInstance("AndroidKeyStore");k.load(null);if(!k.containsAlias(ALIAS)){KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");g.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());g.generateKey();}return (javax.crypto.SecretKey)k.getKey(ALIAS,null);}
 synchronized JSONObject read(){if(cached!=null)return cached;try{String s=context.getSharedPreferences("celikom-a1-owner-session",0).getString("encrypted","");if(s.isEmpty())return cached=new JSONObject();String[] a=s.split(":");Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.decode(a[0],Base64.NO_WRAP)));return cached=new JSONObject(new String(c.doFinal(Base64.decode(a[1],Base64.NO_WRAP)),StandardCharsets.UTF_8));}catch(Exception e){return cached=new JSONObject();}}
 synchronized void save(JSONObject j)throws Exception {
  if(!j.optString("access_token").matches("[a-f0-9]{64}")||!j.optString("refresh_token").matches("[a-f0-9]{64}"))throw new Exception("invalid_session_response");
  j.put("access_until_ms",System.currentTimeMillis()+Math.min(900,j.optInt("expires_in",900))*1000L);
  SharedPreferences p=context.getSharedPreferences("celikom-a1-owner-session",0);
  String previousEncrypted=p.getString("encrypted","");
  JSONObject previous=read();
  JSONObject previousUser=previous.optJSONObject("user");
  long previousUserId=previousUser==null?0L:previousUser.optLong("id",0L);
  String previousScope=NativeSuggestionReceiptScope.fromUserId(previousUserId);
  if(previousScope==null)previousScope=p.getString("suggestion_receipt_account_scope","");
  rememberLegacyScope(p,previousScope,previousEncrypted);
  JSONObject nextUser=j.optJSONObject("user");
  long nextUserId=nextUser==null?0L:nextUser.optLong("id",0L);
  String nextScope=NativeSuggestionReceiptScope.fromUserId(nextUserId);
  Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());
  String s=Base64.encodeToString(c.getIV(),Base64.NO_WRAP)+":"+Base64.encodeToString(c.doFinal(j.toString().getBytes(StandardCharsets.UTF_8)),Base64.NO_WRAP);
  SharedPreferences.Editor editor=p.edit().putString("encrypted",s);
  if(nextScope==null)editor.remove("suggestion_receipt_account_scope");
  else editor.putString("suggestion_receipt_account_scope",nextScope);
  if(!editor.commit())throw new Exception("session_storage_failed");
  cached=j;
 }
 synchronized void clear(){SharedPreferences p=context.getSharedPreferences("celikom-a1-owner-session",0);JSONObject previous=read();JSONObject user=previous.optJSONObject("user");long userId=user==null?0L:user.optLong("id",0L);String scope=NativeSuggestionReceiptScope.fromUserId(userId);if(scope==null)scope=p.getString("suggestion_receipt_account_scope","");rememberLegacyScope(p,scope,p.getString("encrypted",""));cached=new JSONObject();p.edit().remove("encrypted").remove("suggestion_receipt_account_scope").commit();}
}
