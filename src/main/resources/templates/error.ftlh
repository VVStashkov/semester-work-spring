<#import "layout.ftlh" as layout>

<@layout.page title="Ошибка">
    <div class="alert alert-danger">
        <h1>Ошибка ${status!500}</h1>
        <p><strong>${error!}</strong></p>
        <p>${message!}</p>
        <a href="/" class="btn btn-primary">На главную</a>
    </div>
</@layout.page>