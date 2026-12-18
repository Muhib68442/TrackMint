/*
 * TrackMint landing page renderer.
 * Edit docs/data/*.json to change public copy, features, FAQ, download info,
 * changelog, and links. This file only renders that data.
 */
(function ($) {
  'use strict';

  var ICONS = {
    receipt: 'M18 17H6v-2h12v2zm0-4H6v-2h12v2zm0-4H6V7h12v2zM3 22l1.5-1.5L6 22l1.5-1.5L9 22l1.5-1.5L12 22l1.5-1.5L15 22l1.5-1.5L18 22l1.5-1.5L21 22V2l-1.5 1.5L18 2l-1.5 1.5L15 2l-1.5 1.5L12 2l-1.5 1.5L9 2 7.5 3.5 6 2 4.5 3.5 3 2v20z',
    chart: 'M5 9.2h3V19H5zM10.6 5h2.8v14h-2.8zm5.6 8H19v6h-2.8z',
    sliders: 'M3 17v2h6v-2H3zM3 5v2h10V5H3zm10 16v-2h8v-2h-8v-2h-2v6h2zM7 9v2H3v2h4v2h2V9H7z',
    database: 'M12 3c-4.42 0-8 1.79-8 4s3.58 4 8 4 8-1.79 8-4-3.58-4-8-4zm0 10c-4.42 0-8-1.79-8-4v3c0 2.21 3.58 4 8 4s8-1.79 8-4v-3c0 2.21-3.58 4-8 4zm0 6c-4.42 0-8-1.79-8-4v3c0 2.21 3.58 4 8 4s8-1.79 8-4v-3c0 2.21-3.58 4-8 4z',
    shield: 'M12 1 3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4zm0 10.99h7c-.53 4.12-3.28 7.79-7 8.94V12H5V6.3l7-3.11v8.8z',
    spark: 'M12 2l1.8 5.4L19 9l-5.2 1.6L12 16l-1.8-5.4L5 9l5.2-1.6L12 2zm7 13l.9 2.7L22.5 18l-2.6.9L19 21.5l-.9-2.6-2.6-.9 2.6-.9L19 15z',
    undo: 'M12.5 8c-2.65 0-5.05.99-6.9 2.6L2 7v9h9l-3.62-3.62c1.39-1.16 3.16-1.88 5.12-1.88 3.54 0 6.55 2.31 7.6 5.5l2.37-.78C21.08 11.03 17.15 8 12.5 8z',
    download: 'M11 15h2V9.83l2.59 2.58L17 11l-5-5-5 5 1.41 1.41L11 9.83V15zM5 18h14v2H5v-2z',
    check: 'M9 16.17 4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z'
  };

  var DATA = { site: null, features: null, story: null, download: null };

  function esc(value) {
    return $('<div/>').text(value === null || value === undefined ? '' : String(value)).html();
  }

  function textOr(value, fallback) {
    return value === null || value === undefined || value === '' ? fallback : String(value);
  }

  function safeUrl(value) {
    var url = String(value === null || value === undefined ? '' : value).trim();
    if (!url || /^javascript:/i.test(url)) return '#';
    return url;
  }

  function icon(key) {
    var path = ICONS[key] || ICONS.spark;
    return '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="' + path + '"></path></svg>';
  }

  function headHtml(section) {
    if (!section) return '';
    return '' +
      '<p class="eyebrow">' + esc(section.eyebrow) + '</p>' +
      '<h2>' + esc(section.title) + '</h2>' +
      (section.text ? '<p>' + esc(section.text) + '</p>' : '');
  }

  function downloadHref(file) {
    return safeUrl(file && file.name);
  }

  function setDownloadLink($link, file) {
    var name = textOr(file && file.name, '');
    var $a = $link.attr('href', downloadHref(file));
    if (name && !/^https?:\/\//i.test(name)) {
      $a.attr('download', name);
    } else {
      $a.removeAttr('download');
    }
    return $a;
  }

  function renderMeta(meta) {
    if (!meta) return;
    document.title = textOr(meta.title, document.title);
    $('html').attr('lang', textOr(meta.locale, 'en'));
    $('meta[name="description"]').attr('content', textOr(meta.description, ''));
    $('meta[name="theme-color"]').attr('content', textOr(meta.themeColor, ''));
    $('meta[property="og:title"]').attr('content', textOr(meta.title, ''));
    $('meta[property="og:description"]').attr('content', textOr(meta.description, ''));
    $('meta[property="og:url"]').attr('content', safeUrl(meta.siteUrl));
    $('#canonical').attr('href', safeUrl(meta.siteUrl));
  }

  function renderNav(items) {
    if (!$.isArray(items)) return;
    var html = $.map(items, function (item) {
      var cls = item.cta ? ' class="nav-cta"' : '';
      return '<a' + cls + ' href="' + esc(safeUrl(item.href)) + '">' + esc(item.label) + '</a>';
    }).join('');
    $('#siteNav').html(html);
  }

  function renderHero(site, download) {
    var hero = site.hero || {};
    var file = download.file || {};

    $('#brandName').text(textOr(site.brand && site.brand.name, 'TrackMint'));
    $('#heroEyebrow').text(textOr(hero.eyebrow, ''));
    $('#heroTitle').text(textOr(hero.title, ''));
    $('#heroLead').text(textOr(hero.lead, ''));

    setDownloadLink($('#heroPrimary'), file).text(textOr(hero.primaryCta, 'Download for Android'));

    var $secondary = $('#heroSecondary')
      .attr('href', esc(safeUrl(hero.secondaryHref)))
      .text(textOr(hero.secondaryCta, 'See what\'s inside'));
    $secondary.removeAttr('download');

    var badges = $.isArray(hero.badges) ? hero.badges : [];
    $('#heroBadges').html($.map(badges, function (badge) {
      return '<li class="badge">' + esc(badge) + '</li>';
    }).join(''));

    renderPreview(site.preview || {});

    var highlights = $.isArray(site.highlights) ? site.highlights : [];
    $('#highlights').html($.map(highlights, function (item) {
      return '<div class="highlight"><strong>' + esc(item.value) + '</strong><span>' + esc(item.label) + '</span></div>';
    }).join(''));
  }

  function renderPreview(preview) {
    var entries = $.isArray(preview.entries) ? preview.entries : [];
    var rows = $.map(entries, function (entry) {
      var kind = String(entry.type || '').toLowerCase() === 'deposit' ? 'deposit' : 'expense';
      return '' +
        '<div class="entry">' +
          '<div class="entry-name"><strong>' + esc(entry.name) + '</strong><span>' + esc(entry.date) + '</span></div>' +
          '<div class="entry-amount ' + kind + '">' + esc(entry.amount) + '</div>' +
        '</div>';
    }).join('');

    $('#heroVisual').html('' +
      '<div class="phone">' +
        '<div class="phone-screen">' +
          '<div class="phone-top"><span>' + esc(preview.label) + '</span><span class="phone-dot"></span></div>' +
          '<div class="hero-card">' +
            '<p class="label">' + esc(preview.record) + ' · ' + esc(preview.recordNote) + '</p>' +
            '<div class="amount">' + esc(preview.remaining) + '</div>' +
            '<p class="label">Remaining balance</p>' +
          '</div>' +
          '<div class="phone-tiles">' +
            '<div class="tile"><span>Deposits</span><strong>' + esc(preview.income) + '</strong></div>' +
            '<div class="tile"><span>Expenses</span><strong>' + esc(preview.expense) + '</strong></div>' +
          '</div>' +
          '<div class="phone-entries">' + rows + '</div>' +
          '<p class="phone-note">' + esc(preview.note) + '</p>' +
        '</div>' +
      '</div>');
  }

  function renderWhy(story) {
    var why = story.why || {};
    $('#whyHead').html(headHtml(why.section));

    var items = $.isArray(why.items) ? why.items : [];
    $('#whyItems').html($.map(items, function (item) {
      return '' +
        '<article class="principle-card reveal">' +
          '<span class="icon-badge">' + icon(item.icon) + '</span>' +
          '<h3>' + esc(item.title) + '</h3>' +
          '<p>' + esc(item.text) + '</p>' +
        '</article>';
    }).join(''));
  }

  function renderFeatures(features) {
    $('#featuresHead').html(headHtml(features.section));

    var groups = $.isArray(features.groups) ? features.groups : [];
    $('#featureGroups').html($.map(groups, function (group) {
      var rows = $.isArray(group.features) ? group.features : [];
      var list = $.map(rows, function (row) {
        return '<li><strong>' + esc(row.title) + '</strong>' + esc(row.text) + '</li>';
      }).join('');
      return '' +
        '<article class="feature-card reveal">' +
          '<span class="icon-badge">' + icon(group.icon) + '</span>' +
          '<h3>' + esc(group.title) + '</h3>' +
          '<ul>' + list + '</ul>' +
        '</article>';
    }).join(''));
  }

  function renderHow(story) {
    var how = story.how || {};
    $('#howHead').html(headHtml(how.section));

    var steps = $.isArray(how.steps) ? how.steps : [];
    $('#howSteps').html($.map(steps, function (step) {
      return '' +
        '<li class="step reveal"><h3>' + esc(step.title) + '</h3><p>' + esc(step.text) + '</p></li>';
    }).join(''));
  }

  function renderPrivacy(story) {
    var privacy = story.privacy || {};
    $('#privacyHead').html(headHtml(privacy.section));

    var points = $.isArray(privacy.points) ? privacy.points : [];
    var list = $.map(points, function (point) {
      return '<li>' + icon('check') + '<span>' + esc(point) + '</span></li>';
    }).join('');

    $('#privacyPanel').html('' +
      '<h3>Your data, your call.</h3>' +
      '<ul class="check-list">' + list + '</ul>');
  }

  function renderDownload(download) {
    var section = download.section || {};
    var file = download.file || {};
    var steps = $.isArray(download.steps) ? download.steps : [];

    $('#downloadCopy').html(
      '<p class="eyebrow">' + esc(section.eyebrow) + '</p>' +
      '<h2>' + esc(section.title) + '</h2>' +
      '<p>' + esc(section.text) + '</p>' +
      '<ol class="download-steps">' + $.map(steps, function (step, index) {
        return '<li><b>0' + (index + 1) + '</b><span>' + esc(step) + '</span></li>';
      }).join('') + '</ol>'
    );

    var meta = [
      ['Version', textOr(file.version, '—')],
      ['Build', textOr(file.versionCode, '—')],
      ['Requires', textOr(file.minAndroid, '—')]
    ];

    if (file.size) meta.push(['Size', file.size]);
    if (file.sha256) meta.push([textOr(download.checksumLabel, 'SHA-256'), file.sha256]);

    var metaHtml = $.map(meta, function (row) {
      return '<dt>' + esc(row[0]) + '</dt><dd>' + esc(row[1]) + '</dd>';
    }).join('');

    var note = textOr(file.name, '') ? download.note : download.missingNote;

    $('#downloadSide').html('' +
      '<p class="file-label">APK · ' + esc(file.version) + '</p>' +
      '<a class="btn btn-primary btn-block" id="downloadButton" href="' + esc(downloadHref(file)) + '">' +
        icon('download') + esc(textOr(file.label, 'Download APK')) +
      '</a>' +
      '<dl class="file-meta">' + metaHtml + '</dl>' +
      (note ? '<p class="fineprint">' + esc(note) + '</p>' : ''));

    setDownloadLink($('#downloadButton'), file);
  }

  function renderFaq(story) {
    var faq = story.faq || {};
    $('#faqHead').html(headHtml(faq.section));

    var items = $.isArray(faq.items) ? faq.items : [];
    $('#faqList').html($.map(items, function (item) {
      return '' +
        '<details class="faq-item">' +
          '<summary>' + esc(item.q) + '<span class="faq-icon" aria-hidden="true">+</span></summary>' +
          '<p class="faq-answer">' + esc(item.a) + '</p>' +
        '</details>';
    }).join(''));
  }

  function renderChangelog(story) {
    var changelog = story.changelog || {};
    $('#changelogHead').html(headHtml(changelog.section));

    var items = $.isArray(changelog.items) ? changelog.items : [];
    $('#changelogCard').html('' +
      '<div class="release-head"><strong>' + esc(changelog.title) + '</strong><span>Release</span></div>' +
      '<p>' + esc(changelog.text) + '</p>' +
      '<ul class="release-list">' + $.map(items, function (item) {
        return '<li><b>' + esc(item.tag) + '</b><span>' + esc(item.text) + '</span></li>';
      }).join('') + '</ul>');
  }

  function renderFinalCta(site, download) {
    var cta = site.cta || {};
    var file = download.file || {};
    $('#finalCta').html('' +
      '<p class="eyebrow">Ready when you are</p>' +
      '<h2>' + esc(cta.title) + '</h2>' +
      '<p>' + esc(cta.text) + '</p>' +
      '<a class="btn btn-light" id="finalDownload" href="' + esc(downloadHref(file)) + '">' + esc(cta.button) + '</a>');
    setDownloadLink($('#finalDownload'), file);
  }

  function renderFooter(site) {
    var brand = site.brand || {};
    var footer = site.footer || {};

    $('#footerBrand').html('' +
      '<a class="brand" href="#top">' +
        '<img class="brand-mark" src="assets/img/trackmint-mark.svg" alt="" width="38" height="38">' +
        '<span class="brand-name">' + esc(brand.name) + '</span>' +
      '</a>' +
      '<p>' + esc(footer.note) + '</p>');

    var links = $.isArray(footer.links) ? footer.links : [];
    $('#footerLinks').html($.map(links, function (link) {
      return '<a href="' + esc(safeUrl(link.href)) + '">' + esc(link.label) + '</a>';
    }).join(''));

    $('#footerBottom').html(
      '<span>' + esc(footer.copyright) + '</span>' +
      '<span>' + esc(footer.credit) + '</span>');
  }

  function showNotice(message) {
    $('#jsonNotice').text(message).prop('hidden', false);
  }

  function initInteractions() {
    var $toggle = $('#navToggle');
    var $nav = $('#siteNav');

    $toggle.on('click', function () {
      var open = !$nav.hasClass('is-open');
      $nav.toggleClass('is-open', open);
      $toggle.attr('aria-expanded', open ? 'true' : 'false')
        .attr('aria-label', open ? 'Close navigation' : 'Open navigation');
    });

    $(document).on('click', '#siteNav a', function () {
      $nav.removeClass('is-open');
      $toggle.attr('aria-expanded', 'false').attr('aria-label', 'Open navigation');
    });

    $(window).on('scroll', function () {
      $('#siteHeader').toggleClass('is-scrolled', $(window).scrollTop() > 12);

      var scrollPos = $(window).scrollTop() + 110;
      var current = 'home';
      $.each(['why', 'features', 'how', 'privacy', 'download', 'faq'], function (_, id) {
        var $section = $('#' + id);
        if ($section.length && $section.offset().top <= scrollPos) current = id;
      });

      $('#siteNav a').removeClass('is-active')
        .filter('[href="#' + current + '"]').addClass('is-active');
    }).trigger('scroll');

    var reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if ('IntersectionObserver' in window && !reduceMotion) {
      var observer = new IntersectionObserver(function (entries) {
        $.each(entries, function (_, entry) {
          if (entry.isIntersecting) {
            entry.target.classList.add('is-visible');
            observer.unobserve(entry.target);
          }
        });
      }, { threshold: 0.12, rootMargin: '0px 0px -40px 0px' });

      $('.reveal').each(function () { observer.observe(this); });
    } else {
      $('.reveal').addClass('is-visible');
    }
  }

  function renderAll() {
    renderMeta(DATA.site.meta);
    renderNav(DATA.site.nav);
    renderHero(DATA.site, DATA.download);
    renderWhy(DATA.story);
    renderFeatures(DATA.features);
    renderHow(DATA.story);
    renderPrivacy(DATA.story);
    renderDownload(DATA.download);
    renderFaq(DATA.story);
    renderChangelog(DATA.story);
    renderFinalCta(DATA.site, DATA.download);
    renderFooter(DATA.site);
    initInteractions();
  }

  function init() {
    if (window.location.protocol === 'file:') {
      showNotice('Open this page through GitHub Pages or a local web server so jQuery can load the JSON files.');
      return;
    }

    $.when(
      $.getJSON('data/site.json'),
      $.getJSON('data/features.json'),
      $.getJSON('data/story.json'),
      $.getJSON('data/download.json')
    ).done(function (siteResponse, featuresResponse, storyResponse, downloadResponse) {
      DATA.site = siteResponse[0];
      DATA.features = featuresResponse[0];
      DATA.story = storyResponse[0];
      DATA.download = downloadResponse[0];
      renderAll();
    }).fail(function (_xhr, status) {
      showNotice('Could not load site data (' + status + '). Check the JSON files in docs/data/.');
    });
  }

  $(init);
})(jQuery);
