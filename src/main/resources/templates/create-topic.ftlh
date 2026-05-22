<#import "layout.ftlh" as layout>
<@layout.page title="Создать тему в ${club.name()}">
    <h1>Новая тема в клубе "${club.name()}"</h1>
    <form action="/topics/clubs/${club.id()}/create" method="post" enctype="multipart/form-data">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
        <div class="mb-3">
            <label for="title" class="form-label">Заголовок</label>
            <input type="text" id="title" name="title" class="form-control" required>
        </div>
        <div class="mb-3">
            <label for="content" class="form-label">Содержание</label>
            <textarea id="content" name="content" class="form-control" rows="6" required></textarea>
        </div>
        <div class="mb-3">
            <label for="images" class="form-label">Изображения (можно несколько)</label>
            <input type="file" id="images" name="images" class="form-control" multiple accept="image/*">
        </div>
        <button type="submit" class="btn btn-primary">Создать тему</button>
        <a href="/clubs/${club.id()}" class="btn btn-secondary">Отмена</a>
    </form>
</@layout.page>