<#import "layout.ftlh" as layout>
<@layout.page title="Подтверждение email">
    <div class="alert ${success?then('alert-success','alert-danger')}">
        ${message}
    </div>
    <a href="/login" class="btn btn-primary">Перейти ко входу</a>
</@layout.page>