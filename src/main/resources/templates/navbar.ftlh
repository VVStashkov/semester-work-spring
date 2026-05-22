<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <div class="container">
        <a class="navbar-brand" href="/">Клубы по интересам</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarNav">
            <ul class="navbar-nav ms-auto">
                <li class="nav-item"><a class="nav-link" href="/clubs">Клубы</a></li>
                <li class="nav-item"><a class="nav-link" href="/events">События</a></li>
                <#if currentUser??>
                    <li class="nav-item"><a class="nav-link" href="/clubs/create">Создать клуб</a></li>
                    <li class="nav-item"><a class="nav-link" href="/my-clubs">Мои клубы</a></li>
                    <li class="nav-item"><a class="nav-link" href="/profile">Профиль</a></li>
                    <li class="nav-item">
                        <form action="/logout" method="post" style="display: inline;">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                            <button type="submit" class="btn btn-link nav-link" style="display: inline; padding: 0; margin: 0; border: none; background: none;">Выйти</button>
                        </form>
                    </li>
                <#else>
                    <li class="nav-item"><a class="nav-link" href="/login">Вход</a></li>
                    <li class="nav-item"><a class="nav-link" href="/signUp">Регистрация</a></li>
                </#if>
            </ul>
        </div>
    </div>
</nav>