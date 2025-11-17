<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<%-- 1. Inclure le header --%>
<%@ include file="fragments/header.jspf" %>


<div class="d-flex justify-content-between align-items-center mb-3">
    <h2><i class="bi bi-graph-up"></i> Rapport des Ventes</h2>
    <button class="btn btn-outline-secondary" onclick="window.print()">Imprimer</button>
</div>

<table class="table table-striped table-hover align-middle">
    <thead class="table-dark">
    <tr>
        <th scope="col">Date</th>
        <th scope="col">Client</th>
        <th scope="col">Type</th>
        <th scope="col">Article</th>
        <th scope="col" class="text-center">Qté</th>
        <th scope="col" class="text-end">Total</th>
    </tr>
    </thead>
    <tbody>

    <%-- Boucle sur la liste 'reportList' --%>
    <c:forEach var="item" items="${reportList}">
        <tr>
            <td>${item.purchaseDate}</td>
            <td><c:out value="${item.userEmail}"/></td>
            <td>
                <c:choose>
                    <c:when test="${item.type == 'E-Book'}">
                        <span class="badge bg-primary">Livre</span>
                    </c:when>
                    <c:otherwise>
                        <span class="badge bg-success">Produit</span>
                    </c:otherwise>
                </c:choose>
            </td>
            <td><c:out value="${item.itemName}"/></td>
            <td class="text-center">${item.quantity}</td>
            <td class="text-end fw-bold">${item.totalPrice} FCFA</td>
        </tr>
    </c:forEach>

    <c:if test="${empty reportList}">
        <tr>
            <td colspan="6" class="text-center">Aucune vente enregistrée pour le moment.</td>
        </tr>
    </c:if>

    </tbody>
</table>


<%-- 2. Inclure le footer --%>
<%@ include file="fragments/footer.jspf" %>