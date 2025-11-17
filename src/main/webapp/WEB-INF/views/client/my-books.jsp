<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%-- 1. Inclure le header client --%>
<%@ include file="fragments/header.jspf" %>

<h1>Mes Livres Achetés</h1>

<c:choose>
    <c:when test="${empty myBooksList}">
        <div class="alert alert-info mt-4">
            Vous n'avez encore acheté aucun livre.
        </div>
    </c:when>
    <c:otherwise>
        <p>Voici les livres que vous pouvez télécharger.</p>

        <table class="table align-middle mt-4">
            <thead>
            <tr>
                <th style="width: 10%;">Image</th>
                <th style="width: 50%;">Livre</th>
                <th>Actions</th>
            </tr>
            </thead>
            <tbody>

            <c:forEach var="book" items="${myBooksList}">
                <tr>
                    <td>
                        <img src="${book.imagePath}" alt="" class="img-fluid" style="max-height: 75px;">
                    </td>
                    <td><c:out value="${book.title}"/></td>
                    <td>
                        <a href="<c:url value='/download?bookId=${book.id}'/>" class="btn btn-success">
                            <i class="bi bi-download"></i> Télécharger
                        </a>
                    </td>
                </tr>
            </c:forEach>

            </tbody>
        </table>

    </c:otherwise>
</c:choose>

<%-- 2. Inclure le footer client --%>
<%@ include file="fragments/footer.jspf" %>