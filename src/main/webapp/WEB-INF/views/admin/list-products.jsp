<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<%@ include file="fragments/header.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h2><i class="bi bi-box-seam"></i> Gestion du Supermarché</h2>

    <a href="<c:url value='/admin/products/new'/>" class="btn btn-success">
        <i class="bi bi-plus-circle"></i> Nouveau Produit
    </a>
</div>

<table class="table table-striped table-hover align-middle">
    <thead class="table-dark">
    <tr>
        <th>ID</th>
        <th>Image</th>
        <th>Nom</th>
        <th>Prix</th>
        <th>Stock</th>
        <th>Actions</th>
    </tr>
    </thead>
    <tbody>

    <c:forEach var="p" items="${productList}">
        <tr>
            <td>${p.id}</td>
            <td>
                <img src="${p.imagePath}" style="height: 40px; width: 40px; object-fit: cover;" class="rounded">
            </td>
            <td><c:out value="${p.name}"/></td>
            <td>${p.price} FCFA</td>
            <td>
                <c:choose>
                    <c:when test="${p.stock == 0}">
                        <span class="badge bg-danger">Rupture</span>
                    </c:when>
                    <c:when test="${p.stock < 5}">
                        <span class="badge bg-warning text-dark">${p.stock} (Bas)</span>
                    </c:when>
                    <c:otherwise>
                        <span class="badge bg-success">${p.stock}</span>
                    </c:otherwise>
                </c:choose>
            </td>
            <td>
                <a href="<c:url value='/admin/products/edit?id=${p.id}'/>" class="btn btn-sm btn-outline-primary">
                    <i class="bi bi-pencil"></i>
                </a>

                <form action="<c:url value='/admin/products/delete'/>" method="POST" style="display:inline;"
                      onsubmit="return confirm('Supprimer ce produit ?');">
                    <input type="hidden" name="productId" value="${p.id}" />
                    <button type="submit" class="btn btn-sm btn-outline-danger">
                        <i class="bi bi-trash"></i>
                    </button>
                </form>
            </td>
        </tr>
    </c:forEach>

    <c:if test="${empty productList}">
        <tr><td colspan="6" class="text-center">Aucun produit en rayon.</td></tr>
    </c:if>

    </tbody>
</table>

<%@ include file="fragments/footer.jspf" %>