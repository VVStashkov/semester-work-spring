<#import "layout.ftlh" as layout>
<@layout.page title="Мои клубы">
    <h1>Мои клубы</h1>
    <div class="row">
        <#list clubs.content as club>
            <div class="col-md-4 mb-3">
                <div class="card h-100">
                    <div class="card-body">
                        <h5 class="card-title">${club.name()}</h5>
                        <p class="card-text">${club.description()!}</p>
                        <a href="/clubs/${club.id()}" class="btn btn-outline-primary">Перейти</a>
                    </div>
                </div>
            </div>
        </#list>
    </div>
    <nav>
        <ul class="pagination">
            <#if clubs.hasPrevious()>
                <li class="page-item"><a class="page-link" href="?page=${clubs.number - 1}&size=${clubs.size}">Предыдущая</a></li>
            </#if>
            <#if clubs.hasNext()>
                <li class="page-item"><a class="page-link" href="?page=${clubs.number + 1}&size=${clubs.size}">Следующая</a></li>
            </#if>
        </ul>
    </nav>
</@layout.page>