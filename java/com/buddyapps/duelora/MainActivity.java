package com.buddyapps.duelora;

import org.json.JSONArray;
import org.json.JSONObject;

import android.app.Activity;
import com.buddyapps.duelora.play.R;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends Activity implements LocalGameServer.Listener {
    private static final int BG = 0xff0b1010;
    private static final int PANEL = 0xff171e1b;
    private static final int PURPLE = 0xff293630;
    private static final int CYAN = 0xffc9f36b;
    private static final int GOLD_TEXT = 0xff17200d;
    private static final int LINE = 0x334a5c50;
    private static final int LINE_STRONG = 0x66728a76;
    private static final int MUTED = 0xffa4b2a7;
    private LocalGameServer server;
    private TextView status;
    private TextView address;
    private TextView roomCode;
    private TextView players;
    private Button hostButton;
    private Button startButton;
    private Button collectionButton;
    private TextView gameTitle;
    private TextView gameDescription;
    private String selectedGame = "cards-deck";
    private int selectedRounds = 5;
    private String selectedPack = "*";
    private List<PackOption> packOptions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        packOptions = loadPackOptions();
        buildScreen();
    }

    private ScrollView settings, home;
    private LinearLayout roomPanel, gamePanel;
    private Button play;
    private TextView roomInfo, islandTitle, subtitle;
    private Spinner games;
    private final String[] labels = {"Tres en raya", "Piedra, papel o tijera", "Al azar · amistoso", "Duelo de mazos", "Tres coronas"};

    private android.graphics.drawable.GradientDrawable surface(int top, int bottom, int edge) {
        return surface(top, bottom, edge, 15, 1.5f);
    }

    private android.graphics.drawable.GradientDrawable surface(int top, int bottom, int edge, int radiusDp, float strokeDp) {
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top,bottom});
        bg.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) bg.setStroke(Math.max(1, (int)(strokeDp * getResources().getDisplayMetrics().density)), edge);
        return bg;
    }

    private void addGap(LinearLayout parent, int heightDp) {
        parent.addView(new View(this), new LinearLayout.LayoutParams(1, dp(heightDp)));
    }

    private View spinnerBox(Spinner spinner) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setBackground(surface(0xff151d18, 0xff0f1511, LINE_STRONG, 12, 1f));
        wrap.setPadding(dp(8), dp(2), dp(8), dp(2));
        wrap.addView(spinner, new LinearLayout.LayoutParams(-1, dp(46)));
        return wrap;
    }

    private Button styledButton(String label, int top, int bottom, int edge, int textColor) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(textColor);
        b.setTextSize(14);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        b.setBackgroundTintList(null);
        b.setBackground(surface(top, bottom, edge, 14, 1.2f));
        b.setPadding(dp(14), dp(10), dp(14), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(8);
        b.setLayoutParams(lp);
        return b;
    }

    private TextView badge(String label, int size) {
        TextView t = text(label,size,0xfff4f7ff,true);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        t.setShadowLayer(0,0,0,Color.TRANSPARENT);
        t.setPadding(dp(6),dp(4),dp(6),dp(4));
        return t;
    }

    private final TextView[] modes=new TextView[5];

    private void tile(LinearLayout row,String title,int icon,View.OnClickListener action){
        TextView t=badge(title,12);
        t.setSingleLine(true);
        t.setAutoSizeTextTypeUniformWithConfiguration(9,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        t.setCompoundDrawablesWithIntrinsicBounds(0,icon,0,0);
        t.setCompoundDrawablePadding(dp(4));
        t.setGravity(Gravity.CENTER);
        t.setOnClickListener(action);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
        lp.setMargins(dp(2),0,dp(2),0);
        row.addView(t,lp);
    }

    private void modeTile(LinearLayout row,int index,String label,int icon){
        tile(row,label,icon,v->{games.setSelection(index);selectGame(index);});
        modes[index]=(TextView)row.getChildAt(row.getChildCount()-1);
    }

    private void tab(LinearLayout row, String label, boolean active, View.OnClickListener action) {
        TextView t = badge(label,13);
        if(active) {
            t.setBackground(surface(0xffd8ff8b,0xffb8e85c,0xffe7ffb6,12,1.2f));
            t.setTextColor(GOLD_TEXT);
            t.setShadowLayer(0,0,0,0);
        } else {
            t.setBackground(surface(0xff202a24,0xff151c18,LINE,12,1f));
            t.setTextColor(0xffd7e1d8);
        }
        t.setOnClickListener(action);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,-1,1);
        lp.setMargins(dp(4),dp(6),dp(4),dp(6));
        row.addView(t,lp);
    }

    private android.widget.FrameLayout frame;
    private LinearLayout gameScreen;
    private LinearLayout playerBar;
    private android.webkit.WebView web;
    private android.webkit.ValueCallback<Uri[]> files;
    private String exportData;
    private TextView hint;

    private void applyOrientation(String mode) {
        int target = "landscape".equals(mode)
                ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                : ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT;
        if (getRequestedOrientation() != target) {
            setRequestedOrientation(target);
        }
        updatePlayerBarHeight(getResources().getConfiguration().orientation);
    }

    private void updatePlayerBarHeight(int orientation) {
        if (playerBar == null) return;
        boolean landscape = orientation == Configuration.ORIENTATION_LANDSCAPE;
        android.view.ViewGroup.LayoutParams params = playerBar.getLayoutParams();
        if (params != null) {
            int nextHeight = dp(landscape ? 38 : 54);
            if (params.height != nextHeight) {
                params.height = nextHeight;
                playerBar.setLayoutParams(params);
            }
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        updatePlayerBarHeight(newConfig.orientation);
    }

    private void leavePlayer(){
        if(web==null) return;
        frame.removeView(gameScreen);
        gameScreen.removeView(web);
        web.stopLoading();
        web.destroy();
        web=null;
        gameScreen=null;
        playerBar=null;
        applyOrientation("portrait");
    }

    private void joinInvite(String input){
        String url=input.trim();
        if(!url.matches("http://[0-9.]{7,15}:[0-9]{1,5}/[?]key=[A-Z2-9]{6}")){
            status.setText("Pega el enlace completo de invitación, incluido el código.");
            return;
        }
        Uri uri=Uri.parse(url);
        try{
            if(uri.getPort()<1||uri.getPort()>65535||!InetAddress.getByName(uri.getHost()).isSiteLocalAddress())
                throw new IllegalArgumentException();
        }catch(Exception e){status.setText("Usa una dirección privada de tu Wi-Fi.");return;}
        if(address.length()>0){
            status.setText("Desactiva tu servidor antes de unirte a otro.");
            return;
        }
        showPlayer(uri,false);
    }

    private void showPlayer(Uri url,boolean local){
        leavePlayer();
        gameScreen=new LinearLayout(this);
        gameScreen.setOrientation(LinearLayout.VERTICAL);
        gameScreen.setBackgroundColor(BG);
        LinearLayout bar=new LinearLayout(this);
        playerBar=bar;
        bar.setBackgroundColor(BG);
        bar.setPadding(dp(6),0,dp(6),0);
        tab(bar,"‹ Inicio",false,v->{leavePlayer();showMap();});
        bar.addView(badge(!local?"Invitado":address.length()==0?"Individual":"Anfitrión",13),
                new LinearLayout.LayoutParams(0,-1,1));
        tab(bar,"Servidor",false,v->{leavePlayer();showPanel(true);});
        int initialBar = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE ? 38 : 54;
        gameScreen.addView(bar,-1,dp(initialBar));
        web=new android.webkit.WebView(this);
        web.setBackgroundColor(BG);
        android.webkit.WebSettings config=web.getSettings();
        config.setAllowFileAccess(false);
        config.setAllowContentAccess(false);
        config.setDomStorageEnabled(true);
        config.setJavaScriptEnabled(true);
        config.setUserAgentString(config.getUserAgentString()+" DueloraApp/1");
        web.setWebViewClient(new android.webkit.WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(android.webkit.WebView w,android.webkit.WebResourceRequest req){
                return true;
            }
            @Override public android.webkit.WebResourceResponse shouldInterceptRequest(android.webkit.WebView w,android.webkit.WebResourceRequest req){
                Uri u=req.getUrl();
                if("http".equals(u.getScheme()) && url.getAuthority().equals(u.getAuthority())) return null;
                return new android.webkit.WebResourceResponse("text/plain","UTF-8",new java.io.ByteArrayInputStream(new byte[0]));
            }
            @Override public void onReceivedError(android.webkit.WebView w,android.webkit.WebResourceRequest req,android.webkit.WebResourceError err){
                if(req.isForMainFrame() && web==w){
                    Toast.makeText(MainActivity.this,"No se pudo conectar. Comprueba la red y el enlace de sala.",Toast.LENGTH_LONG).show();
                }
            }
        });
        web.setWebChromeClient(new android.webkit.WebChromeClient(){
            @Override public boolean onShowFileChooser(android.webkit.WebView w,android.webkit.ValueCallback<Uri[]> cb,FileChooserParams params){
                if(files!=null) return false;
                files=cb;
                try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json"),41);}
                catch(Exception e){files=null;cb.onReceiveValue(null);}
                return true;
            }
            @Override public boolean onJsPrompt(android.webkit.WebView w,String origin,String message,String data,android.webkit.JsPromptResult result){
                String expectedOrigin = "http://" + url.getAuthority();
                if (!expectedOrigin.equals(origin)) {
                    result.cancel(); return true;
                }
                if ("duelora-orientation".equals(message)) {
                    if ("landscape".equals(data) || "portrait".equals(data)) {
                        runOnUiThread(() -> applyOrientation(data));
                        result.confirm("ok");
                    } else {
                        result.cancel();
                    }
                    return true;
                }
                if(!"duelora-export".equals(message)||data==null||data.length()>2100000||exportData!=null){
                    result.cancel();return true;
                }
                try{
                    JSONObject json=new JSONObject(data);
                    String name=json.getString("name").replaceAll("[^A-Za-z0-9._-]","_");
                    exportData=json.getJSONObject("value").toString();
                    startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/json")
                        .addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,name),42);
                    result.confirm("ok");
                }catch(Exception e){exportData=null;result.cancel();}
                return true;
            }
        });
        gameScreen.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        frame.addView(gameScreen);
        web.loadUrl(url.toString());
    }

    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        Uri uri=result==RESULT_OK && data!=null?data.getData():null;
        if(request==41 && files!=null){
            files.onReceiveValue(uri==null?null:new Uri[]{uri});
            files=null;
        }
        if(request==42 && exportData!=null){
            String json=exportData;
            exportData=null;
            if(uri==null) return;
            try(java.io.OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
                out.write(json.getBytes(StandardCharsets.UTF_8));
                out.flush();
                Toast.makeText(this,"Archivo guardado",Toast.LENGTH_SHORT).show();
            }catch(Exception e){Toast.makeText(this,"No se pudo guardar el archivo",Toast.LENGTH_LONG).show();}
        }
    }

    private void showPanel(boolean room) {
        home.setVisibility(View.GONE);
        settings.setVisibility(View.VISIBLE);
        roomPanel.setVisibility(room ? View.VISIBLE : View.GONE);
        gamePanel.setVisibility(room ? View.GONE : View.VISIBLE);
        settings.scrollTo(0,0);
    }

    private void showMap() {
        settings.setVisibility(View.GONE);
        home.setVisibility(View.VISIBLE);
    }

    @Override public void onBackPressed() {
        if(web!=null){leavePlayer();showMap();}
        else if (settings.getVisibility()==View.VISIBLE) showMap();
        else super.onBackPressed();
    }

    private void buildMap() {
        frame = new android.widget.FrameLayout(this);
        frame.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i.consumeSystemWindowInsets();
        });
        frame.setBackgroundColor(BG);
        home = new ScrollView(this);
        home.setFillViewport(true);
        home.setClipToPadding(false);
        home.setPadding(0, 0, 0, dp(86));
        frame.addView(home);
        LinearLayout world = new LinearLayout(this);
        world.setOrientation(LinearLayout.VERTICAL);
        world.setGravity(Gravity.CENTER_HORIZONTAL);
        world.setPadding(dp(18), dp(10), dp(18), dp(18));
        home.addView(world);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(2),dp(8),dp(2),dp(8));
        TextView brand=badge("DUELORA",18);
        brand.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        brand.setTextColor(0xfff3f5ed);
        brand.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_crown,0,0,0);
        brand.setCompoundDrawablePadding(dp(8));
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView count = badge(" "+catalogCardCount()+" ",12);
        count.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_gallery,0,0,0);
        count.setCompoundDrawablePadding(dp(4));
        count.setPadding(dp(10),dp(6),dp(12),dp(6));
        count.setBackground(surface(0xff202a25,0xff171e1b,LINE,99,1f));
        count.setContentDescription(catalogCardCount()+" cartas en el catálogo");
        count.setOnClickListener(v->launch("gallery"));
        top.addView(count);
        top.addView(new View(this),new LinearLayout.LayoutParams(dp(8),1));
        roomInfo = badge("○  LOCAL",11);
        roomInfo.setPadding(dp(12),dp(6),dp(12),dp(6));
        roomInfo.setBackground(surface(0xff202a25,0xff171e1b,LINE,99,1f));
        roomInfo.setTextColor(0xffd3dfd4);
        roomInfo.setOnClickListener(v->showPanel(true));
        top.addView(roomInfo);
        world.addView(top,-1,dp(58));

        android.widget.FrameLayout feature = new android.widget.FrameLayout(this);
        feature.setBackground(surface(0xff202a25,0xff101615,LINE_STRONG,22,1f));
        feature.setClipToOutline(true);
        LinearLayout.LayoutParams featureParams = new LinearLayout.LayoutParams(-1,dp(220));
        featureParams.topMargin = dp(10);
        world.addView(feature,featureParams);
        android.widget.ImageView art=new android.widget.ImageView(this);
        try(InputStream input=getAssets().open("duel.png")){
            art.setImageBitmap(android.graphics.BitmapFactory.decodeStream(input));
        }catch(IOException ignored){}
        art.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        art.setContentDescription("Ilustración de las cartas de Duelora");
        art.setOnClickListener(v->launch("decks"));
        feature.addView(art,new android.widget.FrameLayout.LayoutParams(-1,-1));
        View scrim=new View(this);
        scrim.setBackground(new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0x00101514,0x44101514,0xf20b1010}));
        feature.addView(scrim,new android.widget.FrameLayout.LayoutParams(-1,-1));
        LinearLayout featureText=new LinearLayout(this);
        featureText.setOrientation(LinearLayout.VERTICAL);
        featureText.setPadding(dp(18),0,dp(18),dp(17));
        featureText.setGravity(Gravity.BOTTOM|Gravity.START);
        TextView tag=badge("DUELORA  /  CARTAS",10);
        tag.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        tag.setTextColor(0xffd8ff8b);
        featureText.addView(tag);
        islandTitle=text("Duelo de mazos",27,Color.WHITE,true);
        islandTitle.setLetterSpacing(-0.025f);
        featureText.addView(islandTitle);
        subtitle=text("Elige tu mazo y reta a alguien cerca.",13,0xffd5dfd7,false);
        subtitle.setPadding(0,dp(3),0,0);
        featureText.addView(subtitle);
        feature.addView(featureText,new android.widget.FrameLayout.LayoutParams(-1,-1));

        TextView sectionLabel=text("ELIGE CÓMO JUGAR",11,0xffa4b2a7,true);
        sectionLabel.setLetterSpacing(0.12f);
        sectionLabel.setPadding(dp(2),dp(22),0,dp(8));
        world.addView(sectionLabel,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout choices=new LinearLayout(this);
        choices.setPadding(0,0,0,0);
        modeTile(choices,3,"Mazos",R.drawable.ic_decks);
        modeTile(choices,2,"Al azar",R.drawable.ic_random);
        modeTile(choices,4,"Tres coronas",R.drawable.ic_crown);
        LinearLayout.LayoutParams choicesParams=new LinearLayout.LayoutParams(-1,dp(76));
        world.addView(choices,choicesParams);
        play=button("JUGAR AHORA   →",CYAN);
        play.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
        play.setTextSize(16);
        play.setTextColor(GOLD_TEXT);
        play.setBackgroundTintList(null);
        play.setBackground(surface(0xffd8ff8b,0xffb8e85c,0xffe7ffb6,16,1f));
        play.setOnClickListener(v->launch("battle"));
        play.setElevation(dp(2));
        LinearLayout.LayoutParams playParams=new LinearLayout.LayoutParams(-1,dp(58));
        playParams.topMargin=dp(14);
        world.addView(play,playParams);
        hint=badge("Entrenamiento individual · Sin conexión",11);
        hint.setTextColor(MUTED);
        hint.setPadding(0,dp(9),0,dp(4));
        world.addView(hint);

        LinearLayout shortcuts=new LinearLayout(this);
        shortcuts.setGravity(Gravity.CENTER_VERTICAL);
        shortcuts.setPadding(dp(14),dp(13),dp(14),dp(13));
        shortcuts.setBackground(surface(0xff18201c,0xff141a17,LINE,18,1f));
        LinearLayout.LayoutParams shortcutParams=new LinearLayout.LayoutParams(-1,-2);
        shortcutParams.topMargin=dp(18);
        world.addView(shortcuts,shortcutParams);
        LinearLayout collectionShortcut=new LinearLayout(this);
        collectionShortcut.setOrientation(LinearLayout.VERTICAL);
        TextView collectionCount=text(catalogCardCount()+"",17,Color.WHITE,true);
        collectionShortcut.addView(collectionCount);
        collectionShortcut.addView(text("cartas en catálogo",11,MUTED,false));
        shortcuts.addView(collectionShortcut,new LinearLayout.LayoutParams(0,-2,1));
        TextView browse=badge("EXPLORAR  →",11);
        browse.setTextColor(0xffd8ff8b);
        browse.setOnClickListener(v->launch("gallery"));
        shortcuts.addView(browse);

        LinearLayout nav=new LinearLayout(this);
        nav.setBackground(surface(0xff171e1b,0xff111614,LINE,20,1f));
        nav.setPadding(dp(5),dp(5),dp(5),dp(7));
        tile(nav,"Inicio",R.drawable.ic_home,v->showMap());
        tile(nav,"Mis cartas",R.drawable.ic_album,v->launch("album"));
        tile(nav,"Galería",R.drawable.ic_gallery,v->launch("gallery"));
        tile(nav,"Mazos",R.drawable.ic_decks,v->launch("decks"));
        tile(nav,"Sobres",R.drawable.ic_packs,v->launch("packs"));
        nav.getChildAt(0).setBackground(surface(0xff27352a,0xff202c22,0xff65784d,13,1f));
        nav.getChildAt(0).setSelected(true);
        android.widget.FrameLayout.LayoutParams navParams=new android.widget.FrameLayout.LayoutParams(
            -1,dp(74),Gravity.BOTTOM);
        navParams.setMargins(dp(12),0,dp(12),dp(6));
        frame.addView(nav,navParams);
        frame.addView(settings);
        setContentView(frame);
        selectGame(3);
        showMap();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(16), dp(14), dp(24));
        root.setBackgroundColor(BG);
        scroll.addView(root);

        Button back=button("‹   Volver al inicio",PURPLE);
        back.setOnClickListener(v->showMap());
        root.addView(back);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(20), dp(20), dp(20));
        roomPanel=card; card.setBackground(surface(PANEL,BG,LINE_STRONG,22,1f));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.topMargin = dp(12);
        root.addView(card, cardParams);

        card.addView(text("SALA LOCAL", 12, CYAN, true));
        status = text("Servidor apagado. Actívalo para recibir invitados por Wi-Fi.", 17, Color.WHITE, true);
        status.setPadding(0, dp(12), 0, dp(12));
        card.addView(status);
        hostButton = button("Activar modo servidor", PURPLE);
        hostButton.setOnClickListener(v -> toggleServer());
        card.addView(hostButton);

        address = text("", 15, Color.WHITE, true);
        address.setTextIsSelectable(true);
        address.setPadding(0, dp(18), 0, dp(4));
        card.addView(address);
        roomCode = text("", 14, CYAN, true);
        roomCode.setPadding(0, dp(4), 0, dp(14));
        card.addView(roomCode);
        Button copy = button("Copiar enlace de invitación", Color.rgb(59, 59, 82));
        copy.setOnClickListener(v -> copyInvite());
        card.addView(copy);
        Button share=button("Compartir invitación",PURPLE);
        share.setOnClickListener(v->{
            if(address.length()==0){
                Toast.makeText(this,"Activa el modo servidor primero.",Toast.LENGTH_SHORT).show();
                return;
            }
            Intent inviteIntent=new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT,address.getText().toString());
            startActivity(Intent.createChooser(inviteIntent,"Invitar a Duelora"));
        });
        card.addView(share);
        collectionButton = button("Entrar en mi sala", CYAN);
        collectionButton.setEnabled(false);
        collectionButton.setOnClickListener(v -> launch("battle"));
        collectionButton.setTextColor(BG); card.addView(collectionButton);

        android.widget.EditText invite=new android.widget.EditText(this);
        invite.setHint("Pega el enlace de otra sala");
        invite.setTextColor(0xfff2f5ef);
        invite.setHintTextColor(MUTED);
        invite.setPadding(dp(14),dp(10),dp(14),dp(10));
        invite.setBackground(surface(0xff151d18,0xff0f1511,LINE_STRONG,12,1f));
        invite.setSingleLine(true);
        invite.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);
        addGap(card,24);
        card.addView(text("UNIRME A OTRA SALA",13,CYAN,true));
        card.addView(invite);
        Button paste=button("Pegar invitación",PURPLE);
        paste.setOnClickListener(v->{
            ClipboardManager c=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            ClipData clip=c.getPrimaryClip();
            if(clip!=null && clip.getItemCount()>0) invite.setText(clip.getItemAt(0).getText());
        });
        card.addView(paste);
        Button join=button("Unirme como jugador",PURPLE);
        join.setOnClickListener(v->joinInvite(invite.getText().toString()));
        card.addView(join);
        TextView help = text("En casa, conectaos a la misma Wi-Fi. Fuera de casa, activa tu punto de acceso y pide al rival que se conecte antes de abrir la sala. No necesitáis Internet.\n\nActiva el servidor y comparte la invitación. En el otro móvil, abre Servidor y pega el enlace o ábrelo en Safari o Chrome. Si no conecta, comprueba el aislamiento de dispositivos de la red. Usa una red de confianza.",14,0xffc3d0c5,false);
        help.setPadding(0, dp(16), 0, 0);
        card.addView(help);

        LinearLayout gameCard = new LinearLayout(this);
        gameCard.setOrientation(LinearLayout.VERTICAL);
        gameCard.setPadding(dp(20), dp(20), dp(20), dp(20));
        gamePanel=gameCard; gameCard.setBackground(surface(PANEL,BG,LINE_STRONG,22,1f));
        LinearLayout.LayoutParams gameParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        gameParams.topMargin = dp(16);
        root.addView(gameCard, gameParams);
        gameCard.addView(text("CARTAS Y MINIJUEGOS", 12, CYAN, true));
        Spinner gamePicker = games = new Spinner(this);
        ArrayAdapter<String> gameAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Tres en raya", "Piedra, papel o tijera",
                        "Al azar · amistoso", "Duelo de mazos","Tres coronas"});
        gameAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        gamePicker.setAdapter(gameAdapter);
        gamePicker.setSelection(3);
        gameCard.addView(gamePicker);
        Spinner packPicker = new Spinner(this);
        ArrayList<String> packLabels = new ArrayList<>();
        packLabels.add("Todas las temporadas · " + catalogCardCount() + " cartas");
        for (PackOption pack : packOptions) {
            packLabels.add(pack.name + " · " + pack.count);
        }
        ArrayAdapter<String> packAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, packLabels);
        packAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        packPicker.setAdapter(packAdapter);
        packPicker.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedPack = position == 0 ? "*" : packOptions.get(position - 1).id;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        Spinner roundsPicker = new Spinner(this);
        ArrayAdapter<String> roundsAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new String[]{"5 rondas", "10 rondas", "20 rondas"});
        roundsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roundsPicker.setAdapter(roundsAdapter);
        gameCard.addView(packPicker);
        gameCard.addView(roundsPicker);
        roundsPicker.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedRounds = new int[]{5, 10, 20}[position];
                refreshTitle();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        gameTitle = text("Tres en raya", 22, Color.WHITE, true);
        gameTitle.setPadding(0, dp(10), 0, dp(4));
        gameCard.addView(gameTitle);
        gameDescription = text("Dos jugadores · turnos alternos · el servidor valida "
                + "cada movimiento.", 14, Color.rgb(190, 190, 208), false);
        gameCard.addView(gameDescription);
        gamePicker.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectGame(position);
                packPicker.setVisibility((position==2||position==4)?View.VISIBLE:View.GONE);
                roundsPicker.setVisibility((position>0&&position<4)?View.VISIBLE:View.GONE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        players = text("Aún no hay jugadores conectados.", 14, Color.WHITE, true);
        players.setPadding(0, dp(14), 0, dp(12));
        card.addView(players);
        startButton = button("Iniciar partida", CYAN);
        startButton.setTextColor(BG);
        startButton.setEnabled(false);
        startButton.setOnClickListener(v -> {
            if (server != null) {
                server.startGame(selectedGame, selectedRounds, selectedPack);
            }
        });
        card.addView(startButton);

        TextView footer = text("Las partidas se alojan en este teléfono. No se crean cuentas "
                + "ni se envían datos a Internet.", 13, Color.rgb(145, 145, 166), false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(22), 0, dp(8));
        root.addView(footer);
        Button choose=button("Aplicar y volver",PURPLE);
        choose.setOnClickListener(v->showMap());
        gameCard.addView(choose);
        settings=scroll;
        buildMap();
    }

    private void refreshTitle() {
        if (selectedGame.equals("cards-crowns")) {
            subtitle.setText("Gana 3 rondas · Los empates no cuentan");
        } else if (selectedGame.equals("cards")) {
            subtitle.setText("Un móvil o Wi-Fi   •   Sin puntos ni premios");
        } else {
            subtitle.setText("1 contra 1" + (selectedGame.equals("ttt") ? "" : "   •   " + selectedRounds + " rondas"));
        }
        play.setText(selectedGame.startsWith("cards") ? "BATALLAR" : "JUGAR");
    }

    private void selectGame(int position) {
        islandTitle.setText(labels[position]);
        for(int i=0;i<modes.length;i++) if(modes[i]!=null){
            boolean chosen=i==position;
            modes[i].setSelected(chosen);
            modes[i].setBackground(chosen?surface(0xffd8ff8b,0xffb8e85c,0xffe7ffb6,14,1f):
                surface(0xff1d2621,0xff151c18,LINE,14,1f));
            modes[i].setTextColor(chosen?GOLD_TEXT:0xffd3ddd4);
        }

        String[] games = {"ttt", "rps", "cards", "cards-deck", "cards-crowns"};
        String[] titles = {"Tres en raya", "Piedra, papel o tijera",
                "Al azar · amistoso", "Duelo de mazos", "Tres coronas"};
        String[] descriptions = {
                "Dos jugadores · turnos alternos · el servidor valida cada movimiento.",
                "Dos jugadores · elección simultánea · el servidor valida el resultado.",
                "Dos personas en un móvil o por Wi-Fi. Sin puntos ni premios.",
                "Equipa un mazo y lanza una de tus cinco cartas por ronda. Conservas las otras cuatro.",
                "Elige entre cinco cartas. Consigue tres victorias antes que tu rival. Los empates no dan coronas."
        };
        selectedGame = games[position];
        refreshTitle();
        gameTitle.setText(titles[position]);
        gameDescription.setText(descriptions[position]);
    }

    private void toggleServer() {
        if(loading) return;
        if(server!=null && address.length()==0){
            if(findLocalIpv4()==null){status.setText("Conecta el Wi-Fi o activa tu punto de acceso.");return;}
            server.stop();
            server=null;
        }
        if (server != null) {
            server.stop();
            server = null;
            hint.setText("Individual · Entrena contra Nova");
            hostButton.setText("Activar modo servidor");
            collectionButton.setEnabled(false);
            address.setText("");
            roomCode.setText("");
            players.setText("Aún no hay jugadores conectados.");
            startButton.setEnabled(false);
            roomInfo.setText("Solo");  status.setText("La sala se ha cerrado.");
            return;
        }
        startRoom(null);
    }

    private boolean loading;
    private void launch(String page) {
        if(server==null) startRoom(page);
        else openPlayer(page);
    }

    private void startRoom(String page) {
        if(loading) return;
        boolean solo=page!=null;
        String network=solo?null:findLocalIpv4();
        if(!solo && network==null){
            showPanel(true);
            status.setText("Conecta ambos teléfonos a la misma Wi-Fi o activa un punto de acceso.");
            return;
        }
        String ip=solo?"127.0.0.1":network;
        loading=true;
        hostButton.setEnabled(false);
        play.setText("CARGANDO…");
        status.setText("Preparando las cartas…");
        new Thread(()->{
            try {
                LocalGameServer room=new LocalGameServer(this,getAssets(),this,InetAddress.getByName(ip));
                room.start();
                runOnUiThread(()->{
                    if(isDestroyed() || isFinishing()){room.stop();return;}
                    server=room;
                    loading=false;
                    refreshTitle();
                    hostButton.setEnabled(true);
                    hostButton.setText(solo?"Activar modo servidor":"Desactivar servidor");
                    hint.setText(solo?"Individual · Entrena contra Nova":"Servidor activo · Duelo por Wi-Fi");
                    collectionButton.setEnabled(!solo);
                    roomInfo.setText(solo?"Solo":"Wi-Fi");
                    address.setText(solo?"":baseUrl(ip));
                    roomCode.setText(solo?"Modo individual":"Código de sala: "+room.getRoomKey());
                    status.setText(solo?"Modo individual. Activa el servidor para invitar a otra persona.":"Comparte el enlace con tu rival.");
                    if(page!=null) openPlayer(page);
                });
            }catch(Exception e){
                runOnUiThread(()->{
                    loading=false;
                    refreshTitle();
                    hostButton.setEnabled(true);
                    showPanel(true);
                    status.setText("No se pudo abrir la sala: "+e.getMessage());
                });
            }
        },"duelora-catalog").start();
    }

    private String baseUrl(String ip){
        return "http://"+ip+":"+server.getPort()+"/?key="+server.getRoomKey();
    }

    private void openPlayer(String page){
        boolean solo=address.length()==0;
        Uri url=Uri.parse(solo?baseUrl("127.0.0.1"):address.getText().toString()).buildUpon()
            .encodedFragment("host="+server.hostKey+"&page="+page+"&mode="+selectedGame+
                "&rounds="+selectedRounds+"&pack="+selectedPack).build();
        showPlayer(url,true);
    }

    private void copyInvite() {
        if(server==null || address.length()==0){
            Toast.makeText(this,"Necesitas una sala en Wi-Fi.",Toast.LENGTH_LONG).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("Invitación Duelora", address.getText()));
        Toast.makeText(this, "Enlace copiado", Toast.LENGTH_SHORT).show();
    }

    private String findLocalIpv4() {
        try {
            for (NetworkInterface network : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!network.isUp() || network.isLoopback()) {
                    continue;
                }
                for (java.net.InetAddress address : Collections.list(network.getInetAddresses())) {
                    if (address instanceof Inet4Address && !address.isLoopbackAddress()
                            && !address.isLinkLocalAddress() && address.isSiteLocalAddress()) {
                        String name = network.getName().toLowerCase(java.util.Locale.ROOT);
                        if (name.startsWith("wlan") || name.startsWith("ap")
                                || name.startsWith("swlan") || name.startsWith("softap") || name.startsWith("wifi") || name.startsWith("eth")) {
                            return address.getHostAddress();
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            return null;
        }
        return null;
    }

    private List<PackOption> loadPackOptions() {
        ArrayList<PackOption> result = new ArrayList<>();
        try (InputStream input = getAssets().open("cards/catalog/packs.json")) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (bytes.size() + count > 256 * 1024) {
                    throw new IOException("El manifiesto de paquetes es demasiado grande.");
                }
                bytes.write(buffer, 0, count);
            }
            JSONArray manifests = new JSONArray(new String(bytes.toByteArray(),
                    StandardCharsets.UTF_8));
            for (int i = 0; i < manifests.length(); i++) {
                JSONObject manifest = manifests.getJSONObject(i);
                result.add(new PackOption(manifest.getString("id"),
                        manifest.getString("name"), manifest.getInt("active_count")));
            }
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("No se pudieron leer los paquetes del catálogo.", e);
        }
    }

    private int catalogCardCount() {
        int count = 0;
        for (PackOption pack : packOptions) {
            count += pack.count;
        }
        return count;
    }

    @Override
    public void onRoomUpdate(int online, int total, String message) {
        runOnUiThread(() -> {
            if (server == null) {
                return;
            }
            players.setText(online + " conectado" + (online == 1 ? "" : "s")
                    + " · " + total + " en la sala");
            if(address.length()==0) return;
            roomInfo.setText("Wi-Fi · "+online); startButton.setEnabled(online >= 2);
            if (message != null && !message.isEmpty()) {
                status.setText(message);
            }
            if (server.isAwaitingNextRound()) {
                startButton.setText("Siguiente ronda");
            } else {
                startButton.setText("Iniciar partida");
            }
        });
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return view;
    }

    private Button button(String value, int color) {
        if(color==PURPLE || color==CYAN){
            Button action=color==CYAN ? styledButton(value,0xffd8ff8b,0xffb8e85c,0xffe7ffb6,GOLD_TEXT)
                : styledButton(value,0xff293630,0xff1b2520,LINE_STRONG,Color.WHITE);
            action.setMinHeight(dp(48));
            android.graphics.drawable.StateListDrawable states=new android.graphics.drawable.StateListDrawable();
            states.addState(new int[]{-android.R.attr.state_enabled},surface(0xff48534a,0xff38433b,LINE));
            states.addState(new int[]{android.R.attr.state_pressed},surface(0xff35483a,0xff27372c,LINE_STRONG));
            states.addState(new int[]{},action.getBackground());
            action.setBackground(states);
            return action;
        }
        Button button = new Button(this);
        button.setText(value);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        return button;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        if (server != null) {
            server.stop();
            server = null;
        }
        leavePlayer();
        super.onDestroy();
    }

    private static final class PackOption {
        final String id;
        final String name;
        final int count;

        PackOption(String id, String name, int count) {
            this.id = id;
            this.name = name;
            this.count = count;
        }
    }
}
