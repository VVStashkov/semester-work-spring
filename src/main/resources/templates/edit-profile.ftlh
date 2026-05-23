<#import "layout.ftlh" as layout>
<@layout.page title="Редактирование профиля">
    <h1>Редактирование профиля</h1>
    <form action="/profile/update-name" method="post">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
        <div class="mb-3">
            <label for="name" class="form-label">Новое имя</label>
            <input type="text" id="name" name="name" class="form-control" value="${user.name}" required>
        </div>
        <button type="submit" class="btn btn-primary">Сохранить</button>
        <a href="/profile" class="btn btn-secondary">Отмена</a>
    </form>
</@layout.page>