<#import "layout.ftlh" as layout>
<@layout.page title="${event.title}">
    <h1>${event.title}</h1>
    <p><strong>Клуб:</strong> <a href="/clubs/${event.club.id}">${event.club.name}</a></p>
    <p><strong>Дата и время:</strong> ${formattedDateTime}</p>
    <p><strong>Место:</strong> ${event.address!}</p>
    <p><strong>Макс. участников:</strong> ${event.maxParticipants!}</p>
    <p><strong>Статус:</strong> ${event.status}</p>

    <#if currentUser??>
        <div class="mt-3">
            <#if registered>
                <form action="/events/${event.id}/cancel" method="post" style="display:inline">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                    <button type="submit" class="btn btn-warning">Отменить запись</button>
                </form>
            <#else>
                <form action="/events/${event.id}/register" method="post" style="display:inline">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                    <button type="submit" class="btn btn-success">Записаться</button>
                </form>
            </#if>

            <#if canEdit>
                <a href="/events/${event.id}/edit" class="btn btn-secondary">Редактировать</a>
                <form action="/events/${event.id}/delete" method="post" style="display:inline" onsubmit="return confirm('Удалить событие?')">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                    <button type="submit" class="btn btn-danger">Удалить</button>
                </form>
            </#if>
        </div>
    </#if>

    <a href="/events" class="btn btn-secondary mt-3">Назад к списку</a>
</@layout.page>