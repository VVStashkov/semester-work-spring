<#import "layout.ftlh" as layout>
<@layout.page title="${topic.title()}">
    <h1>${topic.title()}</h1>
    <p><strong>Автор:</strong> ${topic.authorName()} | <strong>Дата:</strong> <span id="topicDate">${topic.createdAt()}</span></p>
    <div class="card mb-4">
        <div class="card-body">
            ${topic.content()?no_esc}
            <#if topic.imageUrls()?size gt 0>
                <hr>
                <div class="row">
                    <#list topic.imageUrls() as img>
                        <div class="col-md-3 mb-2">
                            <img src="${img}" class="img-fluid rounded" alt="image">
                        </div>
                    </#list>
                </div>
            </#if>
        </div>
    </div>

    <#if canDelete>
        <form action="/topics/${topic.id()}/delete" method="post" class="mb-4">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
            <button type="submit" class="btn btn-danger">Удалить тему</button>
        </form>
    </#if>

    <hr>
    <h3>Комментарии</h3>
    <div id="comments-container">
        <div class="text-muted">Загрузка комментариев...</div>
    </div>

    <#if currentUser??>
        <div class="mt-4">
            <textarea id="newCommentText" class="form-control" rows="3" placeholder="Ваш комментарий..."></textarea>
            <button id="submitComment" class="btn btn-primary mt-2">Отправить</button>
        </div>
    </#if>

    <script>
        function formatDate(dateValue) {
            if (!dateValue) return '';
            if (Array.isArray(dateValue)) {
                const [year, month, day, hour, minute, second] = dateValue;
                const date = new Date(year, month - 1, day, hour, minute, second);
                return date.toLocaleString('ru-RU', {
                    day: '2-digit', month: '2-digit', year: 'numeric',
                    hour: '2-digit', minute: '2-digit'
                });
            }
            const date = new Date(dateValue);
            if (isNaN(date.getTime())) return dateValue;
            return date.toLocaleString('ru-RU', {
                day: '2-digit', month: '2-digit', year: 'numeric',
                hour: '2-digit', minute: '2-digit'
            });
        }

        const topicDateSpan = document.getElementById('topicDate');
        if (topicDateSpan) {
            let rawDate = topicDateSpan.innerText;
            if (rawDate.startsWith('[')) rawDate = JSON.parse(rawDate);
            topicDateSpan.innerText = formatDate(rawDate);
        }

        const topicId = ${topic.id()};
        let currentPage = 0;
        let loading = false;

        function loadComments() {
            if (loading) return;
            loading = true;
            fetch('/api/comments/topic/' + topicId + '?page=' + currentPage + '&size=10')
                .then(response => response.json())
                .then(data => {
                    const container = document.getElementById('comments-container');
                    if (currentPage === 0) container.innerHTML = '';
                    data.content.forEach(comment => {
                        const div = document.createElement('div');
                        div.className = 'card mb-2';
                        const formattedDate = formatDate(comment.createdAt);
                        div.innerHTML = '<div class="card-body">' +
                            '<strong>' + escapeHtml(comment.authorName) + '</strong> ' +
                            '<small class="text-muted">' + formattedDate + '</small>' +
                            '<p class="mt-2">' + escapeHtml(comment.text) + '</p>' +
                            '</div>';
                        container.appendChild(div);
                    });
                    if (data.totalPages > currentPage + 1) {
                        currentPage++;
                        loadComments();
                    } else {
                        loading = false;
                    }
                    if (data.totalPages === 0 && currentPage === 0) {
                        container.innerHTML = '<div class="text-muted">Нет комментариев. Будьте первым!</div>';
                    }
                })
                .catch(err => console.error(err));
        }

        function escapeHtml(str) {
            if (!str) return '';
            return str.replace(/[&<>]/g, function(m) {
                if (m === '&') return '&amp;';
                if (m === '<') return '&lt;';
                if (m === '>') return '&gt;';
                return m;
            });
        }

        loadComments();

        document.getElementById('submitComment')?.addEventListener('click', () => {
            const text = document.getElementById('newCommentText').value.trim();
            if (!text) return;
            fetch('/api/comments', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                credentials: 'include',
                body: JSON.stringify({ topicId: topicId, text: text })
            })
                .then(response => {
                    if (response.ok) {
                        document.getElementById('newCommentText').value = '';
                        currentPage = 0;
                        loadComments();
                    } else if (response.status === 401 || response.status === 403) {
                        alert('Вы не авторизованы. Пожалуйста, войдите.');
                    } else {
                        alert('Ошибка при отправке комментария. Код: ' + response.status);
                    }
                })
                .catch(err => {
                    console.error(err);
                    alert('Ошибка сети');
                });
        });
    </script>
</@layout.page>