<#import "layout.ftlh" as layout>
<@layout.page title="Создание клуба">
    <h1>Создать новый клуб</h1>
    <form action="/clubs/create" method="post">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
        <div class="mb-3">
            <label for="name" class="form-label">Название</label>
            <input type="text" id="name" name="name" class="form-control" required>
        </div>
        <div class="mb-3">
            <label for="description" class="form-label">Описание</label>
            <textarea id="description" name="description" class="form-control" rows="4"></textarea>
        </div>
        <div class="mb-3">
            <label for="tagNames" class="form-label">Теги (через запятую)</label>
            <input type="text" id="tagNames" name="tagNames" class="form-control" placeholder="спорт, книги, IT">
        </div>
        <button type="submit" class="btn btn-primary">Создать</button>
        <a href="/clubs" class="btn btn-secondary">Отмена</a>
    </form>
</@layout.page>