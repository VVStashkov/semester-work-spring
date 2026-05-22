<#import "layout.ftlh" as layout>
<@layout.page title="${event.title()}">
    <h1>${event.title}</h1>
    <p><strong>Клуб:</strong> ${event.clubId} (id)</p>
    <p><strong>Дата и время:</strong> ${event.dateTime}</p>
    <p><strong>Место:</strong> ${event.address!}</p>
    <p><strong>Макс. участников:</strong> ${event.maxParticipants!}</p>
    <p><strong>Статус:</strong> ${event.status}</p>

    <#if currentUser??>
        <#if registered>
            <form action="/events/${event.id()}/cancel" method="post">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                <button type="submit" class="btn btn-warning">Отменить запись</button>
            </form>
        <#else>
            <form action="/events/${event.id()}/register" method="post">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                <button type="submit" class="btn btn-success">Записаться</button>
            </form>
        </#if>
    </#if>
    <a href="/events" class="btn btn-secondary mt-3">Назад к списку</a>
</@layout.page>