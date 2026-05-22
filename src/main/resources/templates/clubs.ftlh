<#import "layout.ftlh" as layout>
<@layout.page title="Список клубов">
    <h1>Клубы</h1>
    <form method="get" class="row g-3 mb-4">
        <div class="col-md-5">
            <input type="text" name="name" class="form-control" placeholder="Название" value="${name!}">
        </div>
        <div class="col-md-5">
            <input type="text" name="tags" class="form-control" placeholder="Теги через запятую" value="${(tags?join(","))!}">
        </div>
        <div class="col-md-2">
            <button type="submit" class="btn btn-primary">Поиск</button>
        </div>
    </form>

    <div class="row">
        <#list clubs.content as club>
            <div class="col-md-4 mb-3">
                <div class="card h-100">
                    <div class="card-body">
                        <h5 class="card-title">${club.name()}</h5>
                        <p class="card-text">${club.description()!}</p>
                        <p class="card-text"><small class="text-muted">Теги: ${club.tagNames()?join(", ")}</small></p>
                        <a href="/clubs/${club.id()}" class="btn btn-outline-primary">Подробнее</a>
                    </div>
                </div>
            </div>
        </#list>
    </div>

    <nav>
        <ul class="pagination">
            <#if clubs.hasPrevious()>
                <li class="page-item"><a class="page-link" href="?page=${clubs.number - 1}&size=${clubs.size}&name=${name!}&tags=${(tags?join(","))!}">Предыдущая</a></li>
            </#if>
            <#if clubs.hasNext()>
                <li class="page-item"><a class="page-link" href="?page=${clubs.number + 1}&size=${clubs.size}&name=${name!}&tags=${(tags?join(","))!}">Следующая</a></li>
            </#if>
        </ul>
    </nav>
</@layout.page>