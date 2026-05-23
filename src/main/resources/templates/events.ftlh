<#import "layout.ftlh" as layout>
<@layout.page title="События">
    <h1>Все предстоящие события</h1>
    <div class="row">
        <#if events?size gt 0>
            <#list events as event>
                <div class="col-md-4 mb-3">
                    <div class="card h-100">
                        <div class="card-body">
                            <h5 class="card-title">${event.title}</h5>
                            <p class="card-text"><strong>Дата:</strong> ${event.formattedDateTime}</p>
                            <p class="card-text"><strong>Место:</strong> ${event.address!}</p>
                            <a href="/events/${event.id}" class="btn btn-outline-primary">Подробнее</a>
                        </div>
                    </div>
                </div>
            </#list>
        <#else>
            <div class="col-12"><p>Нет предстоящих событий.</p></div>
        </#if>
    </div>
    <nav>
        <ul class="pagination">
            <#if eventsPage.hasPrevious()>
                <li class="page-item"><a class="page-link" href="?page=${eventsPage.number - 1}&size=${eventsPage.size}">Предыдущая</a></li>
            </#if>
            <#if eventsPage.hasNext()>
                <li class="page-item"><a class="page-link" href="?page=${eventsPage.number + 1}&size=${eventsPage.size}">Следующая</a></li>
            </#if>
        </ul>
    </nav>
</@layout.page>