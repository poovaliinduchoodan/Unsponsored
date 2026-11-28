package com.unsponsored.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView webView;
    private EditText minInput, maxInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(Color.parseColor("#0B0B0F"));

            webView = new WebView(this);
            root.addView(webView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            WebSettings s = webView.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setDatabaseEnabled(true);
            s.setUseWideViewPort(true);
            s.setLoadWithOverviewMode(true);
            s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
            s.setUserAgentString(s.getUserAgentString().replace("; wv", ""));

            try {
                CookieManager.getInstance().setAcceptCookie(true);
                CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
            } catch (Throwable ignored) {}

            webView.setWebChromeClient(new WebChromeClient());
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    injectPowerTools();
                }

                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    return handleUrl(request.getUrl().toString());
                }

                @Override
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    return handleUrl(url);
                }
            });

            LinearLayout bar = new LinearLayout(this);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setPadding(16, 12, 16, 16);
            bar.setBackgroundColor(Color.parseColor("#13131A"));

            minInput = makePriceBox("₹ Min");
            maxInput = makePriceBox("₹ Max");

            Button goBtn = makePill("Go", "#10B981");
            goBtn.setOnClickListener(v -> applyPriceBracket());

            Button sortBtn = makePill("⇅ Low", "#2563EB");
            sortBtn.setOnClickListener(v -> runTrueLowSort());

            Button dealsBtn = makePill("Deals", "#E11D48");
            dealsBtn.setOnClickListener(v -> openClearanceMenu());

            Button simBtn = makePill("Similar", "#7C3AED");
            simBtn.setOnClickListener(v -> findSimilarItems());

            bar.addView(minInput, makeBoxParams());
            bar.addView(maxInput, makeBoxParams());
            bar.addView(goBtn, makePillParams());
            bar.addView(sortBtn, makePillParams());
            bar.addView(dealsBtn, makePillParams());
            bar.addView(simBtn, makePillParams());

            root.addView(bar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            setContentView(root);
            webView.loadUrl("https://www.amazon.in");
        } catch (Throwable t) {
            TextView err = new TextView(this);
            err.setTextColor(Color.WHITE);
            err.setBackgroundColor(Color.BLACK);
            err.setPadding(32, 64, 32, 32);
            err.setText("Startup Error:\n" + t.toString());
            setContentView(err);
        }
    }

    private boolean handleUrl(String url) {
        if (url.startsWith("http://") || url.startsWith("https://")) {
            if (url.contains("amazon.in") || url.contains("amzn.") || url.contains("google.com") || url.contains("lens.google") || url.contains("pricehistory")) {
                return false;
            }
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) {}
        return true;
    }

    private LinearLayout.LayoutParams makeBoxParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(4, 0, 4, 0);
        return lp;
    }

    private LinearLayout.LayoutParams makePillParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(4, 0, 4, 0);
        return lp;
    }

    private EditText makePriceBox(String hint) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setHintTextColor(Color.parseColor("#71717A"));
        et.setTextColor(Color.WHITE);
        et.setTextSize(12f);
        et.setInputType(InputType.TYPE_CLASS_NUMBER);
        et.setSingleLine(true);
        et.setPadding(16, 10, 16, 10);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#1E1E28"));
        bg.setCornerRadius(20f);
        et.setBackground(bg);
        return et;
    }

    private Button makePill(String text, String hexColor) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(11f);
        b.setAllCaps(false);
        b.setMinimumWidth(0);
        b.setMinWidth(0);
        b.setPadding(18, 8, 18, 8);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(22f);
        b.setBackground(bg);
        return b;
    }

    private void applyPriceBracket() {
        String min = minInput.getText().toString().trim();
        String max = maxInput.getText().toString().trim();
        if (min.isEmpty() && max.isEmpty()) {
            Toast.makeText(this, "Enter Min or Max ₹ price", Toast.LENGTH_SHORT).show();
            return;
        }
        String js = "(function(){" +
                "var u = new URL(window.location.href);" +
                "if('" + min + "') u.searchParams.set('low-price','" + min + "'); else u.searchParams.delete('low-price');" +
                "if('" + max + "') u.searchParams.set('high-price','" + max + "'); else u.searchParams.delete('high-price');" +
                "u.searchParams.set('s','price-asc-rank');" +
                "u.searchParams.delete('page');" +
                "window.location.href = u.toString();" +
                "})();";
        webView.evaluateJavascript(js, null);
    }

    private void runTrueLowSort() {
        String js = "(function(){" +
                "var list = document.querySelector('.s-main-slot');" +
                "if(!list){ alert('Open a search or seller list first'); return; }" +
                "var cards = Array.from(list.querySelectorAll('[data-component-type=\"s-search-result\"]'));" +
                "cards.forEach(function(c){" +
                "  if(c.innerText.includes('Sponsored')){ c.remove(); return; }" +
                "  var p = c.querySelector('.a-price-whole');" +
                "  var val = p ? parseInt(p.innerText.replace(/[^0-9]/g,''),10) : 99999999;" +
                "  c.setAttribute('data-real-price', val);" +
                "});" +
                "cards = Array.from(list.querySelectorAll('[data-component-type=\"s-search-result\"]'));" +
                "cards.sort(function(a,b){ return (+a.getAttribute('data-real-price')) - (+b.getAttribute('data-real-price')); });" +
                "cards.forEach(function(c){ list.appendChild(c); });" +
                "})();";
        webView.evaluateJavascript(js, null);
        Toast.makeText(this, "Ads removed & sorted Low → High", Toast.LENGTH_SHORT).show();
    }

    private void openClearanceMenu() {
        String js = "(function(){" +
                "var old = document.getElementById('unsp-deals');" +
                "if(old){ old.remove(); return; }" +
                "var box = document.createElement('div');" +
                "box.id = 'unsp-deals';" +
                "box.style.cssText = 'position:fixed;bottom:10px;left:10px;right:10px;z-index:999999;background:#16161E;color:#fff;padding:16px;border-radius:18px;border:1px solid #333;font-family:sans-serif;box-shadow:0 10px 30px #000';" +
                "box.innerHTML = '<div style=\"display:flex;justify-content:space-between;margin-bottom:10px;font-weight:800\"><span>Real Price Drops & Hidden Filters</span><span onclick=\"this.parentNode.parentNode.remove()\">✕</span></div>'" +
                "+ '<div style=\"display:grid;grid-template-columns:1fr 1fr;gap:8px;font-size:12px\">'" +
                "+ '<a href=\"https://www.amazon.in/gp/goldbox\" style=\"background:#E11D48;color:#fff;padding:10px;border-radius:10px;text-decoration:none;text-align:center;font-weight:700\">⚡ Today\\'s Real Deals</a>'" +
                "+ '<a href=\"https://www.amazon.in/s?i=warehouse-deals&s=price-asc-rank\" style=\"background:#2563EB;color:#fff;padding:10px;border-radius:10px;text-decoration:none;text-align:center;font-weight:700\">📦 Open-Box / Renewed</a>'" +
                "+ '<a href=\"https://www.amazon.in/s?rh=p_n_deal_type%3A26921224031&s=price-asc-rank\" style=\"background:#059669;color:#fff;padding:10px;border-radius:10px;text-decoration:none;text-align:center;font-weight:700\">📉 Active Price Drops</a>'" +
                "+ '<a href=\"https://www.amazon.in/coupons\" style=\"background:#D97706;color:#fff;padding:10px;border-radius:10px;text-decoration:none;text-align:center;font-weight:700\">✂️ Clip Coupons</a>'" +
                "+ '</div>';" +
                "document.body.appendChild(box);" +
                "})();";
        webView.evaluateJavascript(js, null);
    }

    private void findSimilarItems() {
        String js = "(function(){" +
                "var img = document.querySelector('#landingImage, #main-image-container img, .a-dynamic-image');" +
                "var titleEl = document.querySelector('#productTitle, #title');" +
                "var title = titleEl ? titleEl.innerText.trim().split(' ').slice(1,6).join(' ') : '';" +
                "if(img && img.src){" +
                "  window.location.href = 'https://lens.google.com/uploadbyurl?url=' + encodeURIComponent(img.src);" +
                "} else if(title){" +
                "  window.location.href = 'https://www.amazon.in/s?k=' + encodeURIComponent(title) + '&s=price-asc-rank';" +
                "} else {" +
                "  alert('Open a product page first to find visually similar or cheaper sellers!');" +
                "}" +
                "})();";
        webView.evaluateJavascript(js, null);
    }

    private void injectPowerTools() {
        String js = "(function(){" +
                "function cleanAds(){" +
                "  document.querySelectorAll('[data-component-type=\"s-search-result\"], .s-result-item, [data-cel-widget*=\"sp_\"], [data-cel-widget*=\"sponsored\"]').forEach(function(el){" +
                "    if(el.innerText && (el.innerText.indexOf('Sponsored') !== -1 || el.querySelector('.puis-sponsored-label-text'))){" +
                "      el.style.display = 'none';" +
                "    }" +
                "  });" +
                "}" +
                "cleanAds();" +
                "new MutationObserver(cleanAds).observe(document.body, {childList:true, subtree:true});" +

                "var m = window.location.pathname.match(/\\/(?:dp|gp\\/product)\\/([A-Z0-9]{10})/i);" +
                "if(m && !document.getElementById('unsp-tracker')){" +
                "  var asin = m[1].toUpperCase();" +
                "  var target = document.querySelector('#corePriceDisplay_mobile_feature_div, #corePrice_feature_div, #ppd, #dp-container');" +
                "  if(target){" +
                "    var wrap = document.createElement('div');" +
                "    wrap.id = 'unsp-tracker';" +
                "    wrap.style.cssText = 'margin:12px 0;padding:12px;background:#111318;border:1px solid #2A2E39;border-radius:14px;color:#fff;font-family:sans-serif';" +
                "    wrap.innerHTML = '<div style=\"display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;font-size:12px;font-weight:800\">'" +
                "      + '<span>📉 PRICE HISTORY (' + asin + ')</span>'" +
                "      + '<a href=\"https://www.amazon.in/gp/offer-listing/' + asin + '\" style=\"color:#34D399;text-decoration:none\">Check All Sellers →</a></div>'" +
                "      + '<img src=\"https://graph.keepa.com/pricehistory.png?asin=' + asin + '&domain=in&salesrank=0&amazon=1&new=1&range=180&width=600&height=240\" style=\"width:100%;border-radius:8px;background:#fff\" onerror=\"this.style.display=\\'none\\'\"/>'" +
                "      + '<div style=\"display:flex;gap:8px;margin-top:8px;font-size:11px\">'" +
                "      + '<a href=\"https://pricehistoryapp.com/product/' + asin + '\" style=\"flex:1;text-align:center;background:#1F2937;color:#fff;padding:8px;border-radius:8px;text-decoration:none\">Full Chart</a>'" +
                "      + '<a href=\"https://www.amazon.in/s?k=' + encodeURIComponent((document.querySelector('#productTitle, #title')||{innerText:''}).innerText.trim().split(' ').slice(1,6).join(' ')) + '&s=price-asc-rank\" style=\"flex:1;text-align:center;background:#7C3AED;color:#fff;padding:8px;border-radius:8px;text-decoration:none\">Generic Low→High</a>'" +
                "      + '</div>';" +
                "    target.parentNode.insertBefore(wrap, target.nextSibling);" +
                "  }" +
                "}" +
                "})();";
        webView.evaluateJavascript(js, null);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
