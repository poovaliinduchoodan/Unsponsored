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
            s.setSupportMultipleWindows(false);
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
                    injectPriceAndStateTools();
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
            sortBtn.setOnClickListener(v -> runTrueLowSort(true));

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
        if (url == null || url.isEmpty()) return false;
        if (url.startsWith("intent://")) {
            try {
                Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                String fallback = intent.getStringExtra("browser_fallback_url");
                if (fallback != null && !fallback.isEmpty()) {
                    webView.loadUrl(fallback);
                    return true;
                }
            } catch (Exception ignored) {}
            return true;
        }
        if (url.startsWith("http://") || url.startsWith("https://")) {
            if (url.contains("amazon.in") || url.contains("amzn.in") || url.contains("amzn.to") || url.contains("pricehistoryapp.com") || url.contains("buyhatke.com")) {
                return false;
            }
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Exception ignored) {}
            return true;
        }
        return false;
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
                "try { sessionStorage.setItem('unsp_auto_low', '1'); sessionStorage.setItem('unsp_scroll', '0'); } catch(e){}" +
                "var u = new URL(window.location.href);" +
                "if('" + min + "') u.searchParams.set('low-price','" + min + "'); else u.searchParams.delete('low-price');" +
                "if('" + max + "') u.searchParams.set('high-price','" + max + "'); else u.searchParams.delete('high-price');" +
                "u.searchParams.set('s','price-asc-rank');" +
                "u.searchParams.delete('page');" +
                "window.location.href = u.toString();" +
                "})();";
        webView.evaluateJavascript(js, null);
    }

    private void runTrueLowSort(boolean showToast) {
        String js = "(function(){" +
                "try { sessionStorage.setItem('unsp_auto_low', '1'); } catch(e){}" +
                "var candidates = Array.from(document.querySelectorAll('[data-component-type=\"s-search-result\"], .s-result-item, li.a-carousel-card, [data-asin]'));" +
                "var items = candidates.filter(function(el){" +
                "  return el.querySelector('.a-price .a-offscreen, .a-price-whole') !== null;" +
                "});" +
                "if(!items.length){ return; }" +
                "var minSeen = Infinity;" +
                "items.forEach(function(el){" +
                "  var off = el.querySelector('.a-price .a-offscreen');" +
                "  var wh = el.querySelector('.a-price-whole');" +
                "  var raw = off ? off.textContent : (wh ? wh.textContent : '');" +
                "  var num = parseFloat(raw.replace(/[^0-9.]/g,''));" +
                "  var val = isNaN(num) ? 99999999 : num;" +
                "  if(val < minSeen && val > 0) minSeen = val;" +
                "  el.setAttribute('data-unsp-price', val);" +
                "});" +
                "var parent = items[0].parentElement;" +
                "var sameParent = items.filter(function(el){ return el.parentElement === parent; });" +
                "sameParent.sort(function(a,b){ return parseFloat(a.getAttribute('data-unsp-price')) - parseFloat(b.getAttribute('data-unsp-price')); });" +
                "sameParent.forEach(function(el, idx){" +
                "  var p = parseFloat(el.getAttribute('data-unsp-price'));" +
                "  if(idx < 3 || p === minSeen){ el.style.outline = '2px solid #10B981'; el.style.borderRadius = '10px'; }" +
                "  var badge = el.querySelector('.unsp-min-val');" +
                "  if(badge && isFinite(minSeen)){" +
                "    badge.textContent = (p === minSeen ? '★ Lowest in list: ₹' + minSeen : 'List min seen: ₹' + minSeen);" +
                "  }" +
                "  parent.appendChild(el);" +
                "});" +
                "})();";
        webView.evaluateJavascript(js, null);
        if (showToast) {
            Toast.makeText(this, "Sorted lowest ₹ first & marked list minimum", Toast.LENGTH_SHORT).show();
        }
    }

    private void openClearanceMenu() {
        String js = "(function(){" +
                "var old = document.getElementById('unsp-deals');" +
                "if(old){ old.remove(); return; }" +
                "var qRaw = (document.querySelector('input[name=\"k\"], #nav-search-keywords')||{value:''}).value.trim();" +
                "var q = encodeURIComponent(qRaw || 'refurbished');" +
                "var box = document.createElement('div');" +
                "box.id = 'unsp-deals';" +
                "box.style.cssText = 'position:fixed;bottom:10px;left:10px;right:10px;z-index:999999;background:#16161E;color:#fff;padding:16px;border-radius:18px;border:1px solid #333;font-family:sans-serif;box-shadow:0 10px 30px #000';" +
                "box.innerHTML = '<div style=\"display:flex;justify-content:space-between;margin-bottom:10px;font-weight:800\"><span>Genuine Deals (Refurb / Open-Box / Clearance)</span><span onclick=\"this.parentNode.parentNode.remove()\">✕</span></div>'" +
                "+ '<div style=\"display:grid;grid-template-columns:1fr 1fr;gap:8px;font-size:12px\">'" +
                "+ '<a href=\"https://www.amazon.in/s?k=' + q + '+renewed&s=price-asc-rank\" style=\"background:#059669;color:#fff;padding:10px;border-radius:10px;text-decoration:none;text-align:center;font-weight:700\">♻️ Renewed / Refurb</a>'" +
                "+ '<a href=\"https://www.amazon.in/s?k=' + q + '+open+box&s=price-asc-rank\" style=\"background:#2563EB;color:#fff;padding:10px;border-radius:10px;text-decoration:none;text-align:center;font-weight:700\">📦 Open-Box / Outlet</a>'" +
                "+ '<a href=\"https://www.amazon.in/s?k=' + q + '+clearance&s=price-asc-rank\" style=\"background:#E11D48;color:#fff;padding:10px;border-radius:10px;text-decoration:none;text-align:center;font-weight:700\">🏷️ Clearance Low→High</a>'" +
                "+ '<a href=\"https://www.amazon.in/deals\" style=\"background:#D97706;color:#fff;padding:10px;border-radius:10px;text-decoration:none;text-align:center;font-weight:700\">⚡ Today\\'s Deals</a>'" +
                "+ '</div>';" +
                "document.body.appendChild(box);" +
                "})();";
        webView.evaluateJavascript(js, null);
    }

    private void findSimilarItems() {
        String js = "(function(){" +
                "var titleEl = document.querySelector('#productTitle, #title, h1, h2');" +
                "var rawTitle = titleEl ? titleEl.innerText.trim() : '';" +
                "var cleaned = rawTitle.replace(/[^a-zA-Z0-9 ]/g,' ').split(/\\s+/).filter(function(w){ return w.length > 2; }).slice(0,5).join(' ');" +
                "if(cleaned){" +
                "  window.location.href = 'https://www.amazon.in/s?k=' + encodeURIComponent(cleaned) + '&s=price-asc-rank';" +
                "} else {" +
                "  alert('Open a product page first to search similar items Low → High');" +
                "}" +
                "})();";
        webView.evaluateJavascript(js, null);
    }

    private void injectPriceAndStateTools() {
        String js = "(function(){" +
                // 1. Save scroll position continuously so returning keeps place
                "window.addEventListener('scroll', function(){" +
                "  try { sessionStorage.setItem('unsp_scroll_' + encodeURIComponent(location.pathname + location.search), String(window.scrollY || 0)); } catch(e){}" +
                "}, {passive:true});" +

                // 2. Inject list-view minimum price badge & external tracker lookup links (no broken /product/ASIN 404s)
                "var prices = [];" +
                "document.querySelectorAll('[data-asin]').forEach(function(card){" +
                "  var off = card.querySelector('.a-price .a-offscreen');" +
                "  var wh = card.querySelector('.a-price-whole');" +
                "  var raw = off ? off.textContent : (wh ? wh.textContent : '');" +
                "  var num = parseFloat(raw.replace(/[^0-9.]/g,''));" +
                "  if(!isNaN(num) && num > 0) prices.push(num);" +
                "});" +
                "var listMin = prices.length ? Math.min.apply(null, prices) : null;" +

                "document.querySelectorAll('[data-asin]').forEach(function(card){" +
                "  var asin = (card.getAttribute('data-asin') || '').trim();" +
                "  if(!/^[A-Z0-9]{10}$/i.test(asin)) return;" +
                "  if(card.querySelector('.unsp-mini-hist')) return;" +
                "  var off = card.querySelector('.a-price .a-offscreen');" +
                "  var wh = card.querySelector('.a-price-whole');" +
                "  var raw = off ? off.textContent : (wh ? wh.textContent : '');" +
                "  var cur = parseFloat(raw.replace(/[^0-9.]/g,''));" +
                "  var minText = listMin !== null ? ('Min in list: ₹' + listMin + (!isNaN(cur) && cur === listMin ? ' ★' : '')) : 'ASIN: ' + asin.toUpperCase();" +
                "  var mini = document.createElement('div');" +
                "  mini.className = 'unsp-mini-hist';" +
                "  mini.style.cssText = 'margin:6px 0;padding:6px 8px;background:#111318;border-radius:8px;display:flex;justify-content:space-between;align-items:center;font-size:11px;color:#E5E7EB';" +
                "  mini.innerHTML = '<span class=\"unsp-min-val\" style=\"color:#34D399;font-weight:700\">' + minText + '</span>'" +
                "    + '<a href=\"https://pricehistoryapp.com/amazon-price-history\" style=\"color:#93C5FD;text-decoration:none;font-weight:700\">Tracker →</a>';" +
                "  card.appendChild(mini);" +
                "});" +

                // 3. Product detail page helper bar (no broken image/404 link)
                "var m = window.location.pathname.match(/\\/(?:dp|gp\\/product)\\/([A-Z0-9]{10})/i);" +
                "if(m && !document.getElementById('unsp-tracker')){" +
                "  var asin = m[1].toUpperCase();" +
                "  var target = document.querySelector('#corePriceDisplay_mobile_feature_div, #corePrice_feature_div, #ppd, #dp-container');" +
                "  if(target){" +
                "    var wrap = document.createElement('div');" +
                "    wrap.id = 'unsp-tracker';" +
                "    wrap.style.cssText = 'margin:12px 0;padding:12px;background:#111318;border:1px solid #2A2E39;border-radius:14px;color:#fff;font-family:sans-serif';" +
                "    wrap.innerHTML = '<div style=\"display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;font-size:12px;font-weight:800\">'" +
                "      + '<span>📊 ITEM CHECK (' + asin + ')</span>'" +
                "      + '<a href=\"https://www.amazon.in/gp/offer-listing/' + asin + '\" style=\"color:#34D399;text-decoration:none\">All Sellers →</a></div>'" +
                "      + '<div style=\"font-size:11px;color:#9CA3AF;margin-bottom:8px\">Check full price timeline on Price History or Buyhatke (paste link/ASIN) or compare cheaper similar listings:</div>'" +
                "      + '<div style=\"display:flex;gap:8px;font-size:11px\">'" +
                "      + '<a href=\"https://pricehistoryapp.com/amazon-price-history\" style=\"flex:1;text-align:center;background:#1F2937;color:#fff;padding:8px;border-radius:8px;text-decoration:none\">Price History</a>'" +
                "      + '<a href=\"https://buyhatke.com/amazon-price-history-tracker\" style=\"flex:1;text-align:center;background:#1F2937;color:#fff;padding:8px;border-radius:8px;text-decoration:none\">Buyhatke</a>'" +
                "      + '<a href=\"https://www.amazon.in/s?k=' + encodeURIComponent((document.querySelector('#productTitle, #title')||{innerText:''}).innerText.trim().split(' ').slice(0,5).join(' ')) + '&s=price-asc-rank\" style=\"flex:1;text-align:center;background:#7C3AED;color:#fff;padding:8px;border-radius:8px;text-decoration:none\">Similar Low→High</a>'" +
                "      + '</div>';" +
                "    target.parentNode.insertBefore(wrap, target.nextSibling);" +
                "  }" +
                "}" +

                // 4. Re-apply Low sort & restore scroll position when returning to search/list page
                "try {" +
                "  var autoLow = sessionStorage.getItem('unsp_auto_low') === '1';" +
                "  var savedScroll = parseInt(sessionStorage.getItem('unsp_scroll_' + encodeURIComponent(location.pathname + location.search)) || '0', 10);" +
                "  if(autoLow && document.querySelector('[data-asin]')){" +
                "    var cands = Array.from(document.querySelectorAll('[data-component-type=\"s-search-result\"], .s-result-item, li.a-carousel-card, [data-asin]')).filter(function(el){ return el.querySelector('.a-price .a-offscreen, .a-price-whole') !== null; });" +
                "    if(cands.length){" +
                "      cands.forEach(function(el){ var off = el.querySelector('.a-price .a-offscreen'); var wh = el.querySelector('.a-price-whole'); var raw = off ? off.textContent : (wh ? wh.textContent : ''); var num = parseFloat(raw.replace(/[^0-9.]/g,'')); el.setAttribute('data-unsp-price', isNaN(num) ? 99999999 : num); });" +
                "      var par = cands[0].parentElement; var same = cands.filter(function(el){ return el.parentElement === par; });" +
                "      same.sort(function(a,b){ return parseFloat(a.getAttribute('data-unsp-price')) - parseFloat(b.getAttribute('data-unsp-price')); });" +
                "      same.forEach(function(el){ par.appendChild(el); });" +
                   "if(old){ old.remove(); return; }" +
                "var qRaw = (document.querySelector('input[name=\"k\"], #nav-search-keywords')||{value:''}).value.trim();" +
                "var q = encodeURIComponent(qRaw || 'clearance');" +
                "var box = document.createElement('div');" +
                "box.id = 'unsp-deals';" +
                "box.style.cssText = 'position:fixed;bottom:10px;left:10px;right:10px;z-index:999999;background:#16161E;color:#fff;padding:16px;border-radius:18px;border:1px solid #333;font-family:sans-serif;box-shadow:0 10px 30px #000';" +
                "box.innerHTML = '<div style=\"display:flex;justify-content:space-between;margin-bottom:10px;font-weight:800\"><span>Genuine Deals (Refurbished / Clearance)</span><span onclick=\"this.parentNode.parentNode.remove()\">✕</span></div>'" +
                "+ '<div style=\"display:grid;grid-template-columns:1fr 1fr;gap:8px;font-size:12px\">'" +
                "+ '<a href=\"https://www.amazon.in/s?k=' + q + '+renewed&s=price-asc-rank\" style=\"background:#059669;color:#fff;padding:10px;border-radius:10px;text-decoration:none;text-align:center;font-weight:700\">♻️ Renewed / Refurb</a>'" +
                "+ '<a href=\"https://www.amazon.in/s?k=' + q + '+clearance&s=price-asc-rank\" style=\"background:#E11D48;color:#fff;padding:10px;border-radius:10px;text-decoration:none;text-align:center;font-weight:700\">🏷️ Clearance Low→High</a>'" +
                "+ '<a href=\"https://www.amazon.in/s?k=' + q + '+open+box&s=price-asc-rank\" style=\"background:#2563EB;color:#fff;padding:10px;border-radius:10px;text-decoration:none;text-align:center;font-weight:700\">📦 Open-Box / Outlet</a>'" +
                "+ '<a href=\"https://www.amazon.in/deals\" style=\"background:#D97706;color:#fff;padding:10px;border-radius:10px;text-decoration:none;text-align:center;font-weight:700\">⚡ Today\\'s Deals</a>'" +
                "+ '</div>';" +
                "document.body.appendChild(box);" +
                "})();";
        webView.evaluateJavascript(js, null);
    }

    private void findSimilarItems() {
        String js = "(function(){" +
                "var titleEl = document.querySelector('#productTitle, #title, h1, h2');" +
                "var rawTitle = titleEl ? titleEl.innerText.trim() : '';" +
                "var cleaned = rawTitle.replace(/[^a-zA-Z0-9 ]/g,' ').split(/\\s+/).filter(function(w){ return w.length > 2; }).slice(0,5).join(' ');" +
                "if(cleaned){" +
                "  window.location.href = 'https://www.amazon.in/s?k=' + encodeURIComponent(cleaned) + '&s=price-asc-rank';" +
                "} else {" +
                "  alert('Open a product page first to search similar items Low → High');" +
                "}" +
                "})();";
        webView.evaluateJavascript(js, null);
    }

    private void injectPriceTools() {
        String js = "(function(){" +
                // 1. Compact price history & tracker strip on list cards with an ASIN
                "document.querySelectorAll('[data-asin]').forEach(function(card){" +
                "  var asin = (card.getAttribute('data-asin') || '').trim();" +
                "  if(!/^[A-Z0-9]{10}$/i.test(asin)) return;" +
                "  if(card.querySelector('.unsp-mini-hist')) return;" +
                "  var mini = document.createElement('div');" +
                "  mini.className = 'unsp-mini-hist';" +
                "  mini.style.cssText = 'margin:6px 0;padding:6px 8px;background:#111318;border-radius:8px;display:flex;justify-content:space-between;align-items:center;font-size:11px;color:#E5E7EB';" +
                "  mini.innerHTML = '<span>📉 ASIN: ' + asin.toUpperCase() + '</span>'" +
                "    + '<a href=\"https://pricehistoryapp.com/product/' + asin.toUpperCase() + '\" style=\"color:#34D399;text-decoration:none;font-weight:700\">History & Min →</a>';" +
                "  card.appendChild(mini);" +
                "});" +

                // 2. Full price history graph & tools inside product pages
                "var m = window.location.pathname.match(/\\/(?:dp|gp\\/product)\\/([A-Z0-9]{10})/i);" +
                "if(m && !document.getElementById('unsp-tracker')){" +
                "  var asin = m[1].toUpperCase();" +
                "  var target = document.querySelector('#corePriceDisplay_mobile_feature_div, #corePrice_feature_div, #ppd, #dp-container');" +
                "  if(target){" +
                "    var wrap = document.createElement('div');" +
                "    wrap.id = 'unsp-tracker';" +
                "    wrap.style.cssText = 'margin:12px 0;padding:12px;background:#111318;border:1px solid #2A2E39;border-radius:14px;color:#fff;font-family:sans-serif';" +
                "    wrap.innerHTML = '<div style=\"display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;font-size:12px;font-weight:800\">'" +
                "      + '<span>📉 FULL PRICE HISTORY (' + asin + ')</span>'" +
                "      + '<a href=\"https://www.amazon.in/gp/offer-listing/' + asin + '\" style=\"color:#34D399;text-decoration:none\">All Sellers →</a></div>'" +
                "      + '<img src=\"https://graph.keepa.com/pricehistory.png?asin=' + asin + '&domain=in&salesrank=0&amazon=1&new=1&range=180&width=600&height=240\" style=\"width:100%;border-radius:8px;background:#fff\" onerror=\"this.style.display=\\'none\\'\"/>'" +
                "      + '<div style=\"display:flex;gap:8px;margin-top:8px;font-size:11px\">'" +
                "      + '<a href=\"https://pricehistoryapp.com/product/' + asin + '\" style=\"flex:1;text-align:center;background:#1F2937;color:#fff;padding:8px;border-radius:8px;text-decoration:none\">PriceHistory Chart</a>'" +
                "      + '<a href=\"https://www.amazon.in/s?k=' + encodeURIComponent((document.querySelector('#productTitle, #title')||{innerText:''}).innerText.trim().split(' ').slice(0,5).join(' ')) + '&s=price-asc-rank\" style=\"flex:1;text-align:center;background:#7C3AED;color:#fff;padding:8px;border-radius:8px;text-decoration:none\">Similar Low→High</a>'" +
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
