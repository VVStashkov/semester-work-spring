<#import "layout.ftlh" as layout>
<@layout.page title="Создание события">
    <h1>Создать событие</h1>
    <#if error??><div class="alert alert-danger">${error}</div></#if>
    <form action="/clubs/${clubId}/events/create" method="post">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
        <input type="hidden" name="clubId" value="${clubId}" />

        <div class="mb-3">
            <label for="title" class="form-label">Название</label>
            <input type="text" id="title" name="title" class="form-control" value="${event.title!}" required>
        </div>
        <div class="mb-3">
            <label for="address" class="form-label">Адрес</label>
            <input type="text" id="address" name="address" class="form-control" value="${event.address!}">
        </div>
        <div class="mb-3">
            <label for="dateTime" class="form-label">Дата и время</label>
            <input type="datetime-local" id="dateTime" name="dateTime" class="form-control" required>
        </div>
        <div class="mb-3">
            <label for="maxParticipants" class="form-label">Максимум участников</label>
            <input type="number" id="maxParticipants" name="maxParticipants" class="form-control" value="${event.maxParticipants!}">
        </div>
        <div class="mb-3">
            <label for="status" class="form-label">Статус</label>
            <select id="status" name="status" class="form-control">
                <option value="PLANNED" <#if event.status == "PLANNED">selected</#if>>PLANNED</option>
                <option value="COMPLETED" <#if event.status == "COMPLETED">selected</#if>>COMPLETED</option>
                <option value="CANCELED" <#if event.status == "CANCELED">selected</#if>>CANCELED</option>
            </select>
        </div>
        <button type="submit" class="btn btn-primary">Создать</button>
        <a href="/clubs/${clubId}" class="btn btn-secondary">Отмена</a>
    </form>
</@layout.page>