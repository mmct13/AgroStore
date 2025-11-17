<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%-- 1. Inclure le header --%>
<%@ include file="fragments/header.jspf" %>


<div class="d-flex justify-content-between align-items-center mb-3">
    <h2>Gestion des Livres</h2>

    <a href="<c:url value='/admin/books/new'/>" class="btn btn-primary">
        <i class="bi bi-plus-circle"></i> Ajouter un livre
    </a>
</div>

<table class="table table-striped table-hover">
    <thead class="table-dark">
    <tr>
        <th scope="col">ID</th>
        <th scope="col">Titre</th>
        <th scope="col">Auteur</th>
        <th scope="col">Prix</th>
        <th scope="col" style="width: 200px;">Actions</th>
    </tr>
    </thead>
    <tbody>

    <%-- Boucle sur la liste 'bookList' fournie par la Servlet --%>
    <c:forEach var="book" items="${bookList}">
        <tr>
            <th scope="row">${book.id}</th>
            <td><c:out value="${book.title}"/></td>
            <td><c:out value="${book.author}"/></td>
            <td>${book.price} FCFA</td>
            <td>
                <a href="<c:url value='/admin/books/edit?id=${book.id}'/>" class="btn btn-sm btn-outline-secondary">
                    <i class="bi bi-pencil-square"></i> Modifier
                </a>
                <form action="<c:url value='/admin/books/delete'/>" method="POST" style="display:inline;"
                      onsubmit="return confirm('Êtes-vous sûr de vouloir supprimer ce livre ?');">

                    <input type="hidden" name="bookId" value="${book.id}" />

                    <button type="submit" class="btn btn-sm btn-outline-danger">
                        <i class="bi bi-trash"></i> Supprimer
                    </button>
                </form>
            </td>
        </tr>
    </c:forEach>

    <c:if test="${empty bookList}">
        <tr>
            <td colspan="4" class="text-center">Aucun livre trouvé.</td>
        </tr>
    </c:if>

    </tbody>
</table>


<%-- 2. Inclure le footer --%>
<%@ include file="fragments/footer.jspf" %>