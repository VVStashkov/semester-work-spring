<#import "layout.ftlh" as layout>
<@layout.page title="${club.name()}">
    <div class="d-flex justify-content-between align-items-center">
        <h1>${club.name()}</h1>
        <div>
            <#if currentUser??>
                <#if isMember>
                    <form action="/clubs/${club.id()}/leave" method="post" style="display:inline">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                        <button type="submit" class="btn btn-warning">Покинуть клуб</button>
                    </form>
                <#else>
                    <form action="/clubs/${club.id()}/join" method="post" style="display:inline">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                        <button type="submit" class="btn btn-success">Вступить в клуб</button>
                    </form>
                </#if>
            </#if>
        </div>
    </div>
    <p class="lead">${club.description()!}</p>
    <p><strong>Дата создания:</strong> ${formattedCreatedAt}</p>
    <#if club.tagNames()?size gt 0>
        <p><strong>Теги:</strong> ${club.tagNames()?join(", ")}</p>
    </#if>

    <hr>
    <div class="d-flex justify-content-between align-items-center">
        <h3>Темы клуба</h3>
        <#if currentUser??>
            <a href="/topics/clubs/${club.id()}/create" class="btn btn-primary">Создать тему</a>
        </#if>
    </div>
    <div class="list-group mt-3">
        <#list topics.content as topic>
            <a href="/topics/${topic.getId()}" class="list-group-item list-group-item-action">
                <div class="d-flex w-100 justify-content-between">
                    <h5 class="mb-1">${topic.getTitle()}</h5>
                    <small>${topic.getCreatedAt()} | комментариев: ${topic.getCommentCount()}</small>
                </div>
                <p class="mb-1">
                    <#assign content = topic.getContent()! />
                    <#if content?length gt 100>
                        ${content?substring(0, 100)}...
                    <#else>
                        ${content}
                    </#if>
                </p>
            </a>
        </#list>
    </div>
</@layout.page>