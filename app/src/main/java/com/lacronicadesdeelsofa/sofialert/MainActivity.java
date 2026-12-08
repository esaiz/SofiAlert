package com.lacronicadesdeelsofa.sofialert;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

/**
 * Muestra las puntuaciones de #SofiAlert, que publica La Crónica desde el Sofá en su web.
 * Las páginas del blog se quedan en la app; los enlaces de fuera (los partidos en nba.com) se abren fuera.
 */
public class MainActivity extends Activity {

    static final String URL_PUNTUACIONES = "https://lacronicadesdeelsofa.com/sofialert/app";
    private static final String DOMINIO = "lacronicadesdeelsofa.com";

    private WebView web;
    private OnBackInvokedCallback atras;

    @Override
    @SuppressLint("SetJavaScriptEnabled") // la página lo necesita; solo se navega por el blog (ver Cliente)
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_main);
        ajustarABordes(findViewById(R.id.raiz));

        web = findViewById(R.id.web);
        WebSettings ajustes = web.getSettings();
        ajustes.setJavaScriptEnabled(true); // la página usa jQuery y la API de WordPress
        ajustes.setDomStorageEnabled(true);
        web.setWebViewClient(new Cliente());

        if (estado == null || web.restoreState(estado) == null) {
            web.loadUrl(URL_PUNTUACIONES);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle estado) {
        super.onSaveInstanceState(estado);
        web.saveState(estado);
    }

    /**
     * Desde Android 15 la app dibuja siempre bajo las barras del sistema; en 11–14 se pide lo mismo, para que todas
     * se comporten igual. En los dos casos el contenido se aparta de las barras con márgenes.
     */
    @SuppressWarnings("deprecation") // setDecorFitsSystemWindows: obsoleta desde Android 15, solo se llama en 11–14
    private void ajustarABordes(View raiz) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return; // antes de Android 11 el sistema ya coloca el contenido entre las barras
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            getWindow().setDecorFitsSystemWindows(false);
        }
        raiz.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets barras = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return WindowInsets.CONSUMED;
        });
    }

    /** Atrás vuelve a la página anterior; sin historial, cierra la app (y Android anima el gesto). */
    private void actualizarAtras() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return; // ver onBackPressed
        }
        OnBackInvokedDispatcher despachador = getOnBackInvokedDispatcher();
        if (web.canGoBack() && atras == null) {
            atras = () -> web.goBack();
            despachador.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, atras);
        } else if (!web.canGoBack() && atras != null) {
            despachador.unregisterOnBackInvokedCallback(atras);
            atras = null;
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    @SuppressLint("GestureBackNavigation") // solo hasta Android 12; desde el 13 lo hace actualizarAtras
    public void onBackPressed() {
        if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private class Cliente extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView vista, WebResourceRequest peticion) {
            Uri uri = peticion.getUrl();
            String host = uri.getHost();
            if (host != null && (host.equals(DOMINIO) || host.endsWith("." + DOMINIO))) {
                return false;
            }
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (ActivityNotFoundException e) {
                return false; // sin navegador ni app que lo abra: se queda en la app
            }
            return true;
        }

        @Override
        public void doUpdateVisitedHistory(WebView vista, String url, boolean recarga) {
            actualizarAtras();
        }

        @Override
        public void onReceivedError(WebView vista, WebResourceRequest peticion, WebResourceError error) {
            if (peticion.isForMainFrame()) {
                String aviso = "<p style='font-family:sans-serif;padding:24px;text-align:center'>"
                        + getString(R.string.sin_conexion) + "</p>";
                vista.loadDataWithBaseURL(null, aviso, "text/html", "utf-8", null);
            }
        }
    }
}
