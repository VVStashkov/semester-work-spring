<#import "layout.ftlh" as layout>
<@layout.page title="Профиль">
    <h1>Профиль пользователя</h1>
    <#if RequestParameters.updated??>
        <div class="alert alert-success">Имя успешно обновлено</div>
    </#if>
    <table class="table">
        <tr><th>Имя</th><td>${user.name}</td></tr>
        <tr><th>Email</th><td>${user.email}</td></tr>
        <tr><th>Дата регистрации</th><td>${formattedRegisteredAt}</td></tr>
        <tr><th>Роль</th><td>${user.role}</td></tr>
    </table>
    <a href="/profile/edit" class="btn btn-secondary">Редактировать профиль</a>
</@layout.page>