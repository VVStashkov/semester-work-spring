<#macro page title="Clubs App">
    <!DOCTYPE html>
    <html lang="ru">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>${title}</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="/css/style.css" rel="stylesheet">
        <#if head??><@head/></#if>
    </head>
    <body class="d-flex flex-column min-vh-100">
    <#include "navbar.ftlh">
    <div class="container my-4 flex-grow-1">
        <#nested>
    </div>
    <#include "footer.ftlh">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/js/bootstrap.bundle.min.js"></script>
    <#if scripts??><@scripts/></#if>
    </body>
    </html>
</#macro>