<#import "layout.ftlh" as layout>
<@layout.page title="События">
    <h1>Все предстоящие события</h1>
    <div class="row">
        <#list events.content as event>
            <div class="col-md-4 mb-3">
                <div class="card h-100">
                    <div class="card-body">
                        <h5 class="card-title">${event.title}</h5>
                        <p class="card-text">Клуб: ${event.clubId} (id)</p>
                        <p class="card-text"><strong>Дата:</strong> ${event.dateTime}</p>
                        <p class="card-text"><strong>Место:</strong> ${event.address!}</p>
                        <a href="/events/${event.id}" class="btn btn-outline-primary">Подробнее</a>
                    </div>
                </div>
            </div>
        </#list>
    </div>
    <nav>
        <ul class="pagination">
            <#if events.hasPrevious()>
                <li class="page-item"><a class="page-link" href="?page=${events.number - 1}&size=${events.size}">Предыдущая</a></li>
            </#if>
            <#if events.hasNext()>
                <li class="page-item"><a class="page-link" href="?page=${events.number + 1}&size=${events.size}">Следующая</a></li>
            </#if>
        </ul>
    </nav>
</@layout.page>