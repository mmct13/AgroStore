<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<%-- Inclure le header --%>
<%@ include file="fragments/header.jspf" %>

<div class="row mb-4">
    <div class="col-12">
        <h1><i class="bi bi-shop"></i> Le Supermarché</h1>
        <p class="text-muted">Commandez nos produits frais et locaux.</p>
    </div>
</div>

<div class="row row-cols-1 row-cols-md-3 row-cols-lg-4 g-4">
    <c:forEach var="p" items="${productList}">
        <div class="col">
            <div class="card h-100 shadow-sm">

                <img src="${p.imagePath}" class="card-img-top" alt="${p.name}" style="height: 200px; object-fit: cover;">

                <div class="card-body">
                    <h5 class="card-title">${p.name}</h5>
                    <p class="card-text small">${p.description}</p>

                    <div class="d-flex justify-content-between align-items-center mt-3">
                        <span class="fw-bold fs-5">${p.price} FCFA</span>

                        <c:choose>
                            <c:when test="${p.stock > 0}">
                                <span class="badge bg-success">Stock: ${p.stock}</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-danger">Rupture</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <div class="card-footer bg-white border-0 p-3">
                    <c:choose>
                        <c:when test="${p.stock > 0}">
                            <form action="<c:url value='/cart/add'/>" method="POST" class="d-flex gap-2">
                                <input type="hidden" name="productId" value="${p.id}" />

                                <input type="number" name="quantity" class="form-control" value="1" min="1" max="${p.stock}" style="width: 70px;">

                                <button type="submit" class="btn btn-primary w-100">
                                    <i class="bi bi-cart-plus"></i>
                                </button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <button class="btn btn-secondary w-100" disabled>Indisponible</button>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </c:forEach>

    <c:if test="${empty productList}">
        <p>Aucun produit disponible pour le moment.</p>
    </c:if>
</div>

<%-- Inclure le footer --%>
<%@ include file="fragments/footer.jspf" %>