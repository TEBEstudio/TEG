package pl.tebestudio.teg.probe;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import android.view.View;
import android.net.Uri;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Source;
import org.json.JSONObject;
import org.json.JSONArray;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

public final class ProbeActivity extends Activity {
    private static final int PICK_CONFIG = 41;
    private static final String APP_NAME = "p0-probe-";
    private static final java.util.Set<String> APPROVED = new java.util.HashSet<>(java.util.Arrays.asList("teg-dev-be041", "teg-family-a", "teg-family-b"));
    private TextView status;
    private Button start;
    private FirebaseApp app;
    private boolean running;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int p = (int)(24 * getResources().getDisplayMetrics().density);
        layout.setPadding(p,p,p,p);
        TextView heading = new TextView(this);
        heading.setText("TEG — P0-01");
        heading.setTextSize(25);
        layout.addView(heading);
        status = new TextView(this);
        status.setText("Test projects only. Select a local DEV, family A or family B configuration.");
        status.setTextSize(16);
        start = new Button(this);
        start.setText("Select configuration and test");
        start.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, PICK_CONFIG);
        });
        layout.addView(start);
        layout.addView(status);
        setContentView(layout);
    }
    private void line(String s) { status.append("\n" + s); }
    private void finishTest() {
        running=false;
        if(app != null) FirebaseAuth.getInstance(app).signOut();
        start.setEnabled(true);
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request,result,data);
        if(request != PICK_CONFIG || result != RESULT_OK || data == null || running) return;
        try {
            Uri uri=data.getData();
            if(uri == null) throw new IllegalArgumentException();
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            try(InputStream in=getContentResolver().openInputStream(uri)) {
                if(in == null) throw new IllegalArgumentException();
                byte[] buf=new byte[4096]; int n;
                while((n=in.read(buf))!=-1) {
                    if(out.size()+n>65536) throw new IllegalArgumentException();
                    out.write(buf,0,n);
                }
            }
            JSONObject config=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8));
            JSONObject project=config.getJSONObject("project_info");
            String id=project.getString("project_id");
            // Only the three explicitly approved synthetic test projects.
            if(!APPROVED.contains(id)) throw new IllegalArgumentException();
            JSONArray clients=config.getJSONArray("client"); JSONObject client=null;
            for(int j=0;j<clients.length();j++) {
                JSONObject c=clients.getJSONObject(j);
                if(getPackageName().equals(c.getJSONObject("client_info").getJSONObject("android_client_info").getString("package_name"))) { client=c; break; }
            }
            if(client==null) throw new IllegalArgumentException();
            FirebaseOptions options=new FirebaseOptions.Builder()
                .setProjectId(id)
                .setApplicationId(client.getJSONObject("client_info").getString("mobilesdk_app_id"))
                .setApiKey(client.getJSONArray("api_key").getJSONObject(0).getString("current_key"))
                .build();
            String name=APP_NAME+id;
            FirebaseApp selected=null;
            for(FirebaseApp candidate: FirebaseApp.getApps(this)) {
                if(name.equals(candidate.getName())) { selected=candidate; break; }
            }
            if(selected!=null && !selected.getOptions().equals(options)) throw new IllegalArgumentException();
            app=selected!=null?selected:FirebaseApp.initializeApp(this,options,name);
            if(!id.equals(app.getOptions().getProjectId())) throw new IllegalStateException();
            running=true; start.setEnabled(false);
            status.setText("Project: "+id+"\nConfiguration accepted.\nSigning in anonymously…");
            FirebaseAuth auth=FirebaseAuth.getInstance(app);
            auth.signOut();
            auth.signInAnonymously().addOnCompleteListener(this, t -> {
                if(!t.isSuccessful() || t.getResult().getUser()==null || !t.getResult().getUser().isAnonymous()) {
                    line("Anonymous authentication: FAIL"); finishTest(); return;
                }
                line("Anonymous authentication: PASS");
                FirebaseFirestore db=FirebaseFirestore.getInstance(app);
                db.document("probes/p0-01").get(Source.SERVER).addOnCompleteListener(this, r -> {
                    boolean denied=isDenied(r.getException());
                    line("Server read denied: "+(denied?"PASS":"FAIL"));
                    if(!denied) { line("STOP: unexpected read result."); finishTest(); return; }
                    db.document("probes/p0-01").set(Collections.singletonMap("synthetic",true)).addOnCompleteListener(this,w -> {
                        boolean writeDenied=isDenied(w.getException());
                        line("Server write denied: "+(writeDenied?"PASS":"FAIL"));
                        line(writeDenied?"Smoke test complete. G01 still partial.":"STOP: unexpected write result; inspect rules.");
                        finishTest();
                    });
                });
            });
        } catch(Exception e) {
            status.setText("Invalid or incompatible local test configuration. No test completed.");
            finishTest();
        }
    }
    private static boolean isDenied(Exception e) {
        return e instanceof FirebaseFirestoreException && ((FirebaseFirestoreException)e).getCode()==FirebaseFirestoreException.Code.PERMISSION_DENIED;
    }
}
