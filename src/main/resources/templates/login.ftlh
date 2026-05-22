<#import "layout.ftlh" as layout>

<@layout.page title="Вход">
    <div class="row justify-content-center">
        <div class="col-md-6">
            <div class="card">
                <div class="card-header">Вход</div>
                <div class="card-body">
                    <#if RequestParameters.error??>
                        <div class="alert alert-danger">Неверный логин или пароль</div>
                    </#if>
                    <#if RequestParameters.logout??>
                        <div class="alert alert-info">Вы вышли из системы</div>
                    </#if>
                    <#if RequestParameters.registered??>
                        <div class="alert alert-success">Регистрация прошла успешно. Подтвердите email.</div>
                    </#if>
                    <form action="/login" method="post">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                        <div class="mb-3">
                            <label for="username" class="form-label">Email</label>
                            <input type="text" id="username" name="username" class="form-control" required>
                        </div>
                        <div class="mb-3">
                            <label for="password" class="form-label">Пароль</label>
                            <input type="password" id="password" name="password" class="form-control" required>
                        </div>
                        <button type="submit" class="btn btn-primary">Войти</button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</@layout.page>