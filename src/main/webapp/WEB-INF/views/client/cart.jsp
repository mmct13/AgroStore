<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%-- 1. Inclure le header client --%>
<%@ include file="fragments/header.jspf" %>

<h1>Votre Panier</h1>

<h1>Votre Panier</h1>

<c:choose>
    <c:when test="${sessionScope.cart.isEmpty()}">
        <div class="alert alert-info mt-4">Votre panier est vide.</div>
    </c:when>
    <c:otherwise>

        <%-- 1. TABLEAU DES LIVRES (Si présent) --%>
        <c:if test="${not empty sessionScope.cart.items}">
            <h4 class="mt-4"><i class="bi bi-book"></i> Livres (Numérique)</h4>
            <table class="table align-middle">
                <thead>
                <tr>
                    <th>Titre</th>
                    <th>Prix</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="entry" items="${sessionScope.cart.items}">
                    <tr>
                        <td>${entry.value.book.title}</td>
                        <td>${entry.value.book.price} FCFA</td>
                        <td>
                            <form action="<c:url value='/cart/remove'/>" method="POST">
                                <input type="hidden" name="bookId" value="${entry.value.book.id}" />
                                <button type="submit" class="btn btn-sm btn-danger"><i class="bi bi-trash"></i></button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:if>

        <%-- 2. TABLEAU DES PRODUITS (Si présent) --%>
        <c:if test="${not empty sessionScope.cart.productDetails}">
            <h4 class="mt-4"><i class="bi bi-box-seam"></i> Produits (Livraison)</h4>
            <table class="table align-middle">
                <thead>
                <tr>
                    <th>Produit</th>
                    <th>Prix Unit.</th>
                    <th>Quantité</th>
                    <th>Total Ligne</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="entry" items="${sessionScope.cart.productDetails}">
                    <%-- On récupère l'ID, le produit et la quantité --%>
                    <c:set var="pid" value="${entry.key}" />
                    <c:set var="product" value="${entry.value}" />
                    <c:set var="qty" value="${sessionScope.cart.productQuantities[pid]}" />

                    <tr>
                        <td>${product.name}</td>
                        <td>${product.price} FCFA</td>
                        <td>${qty}</td>
                        <td>${product.price * qty} FCFA</td>
                        <td>
                            <form action="<c:url value='/cart/remove'/>" method="POST">
                                <input type="hidden" name="productId" value="${product.id}" />
                                <button type="submit" class="btn btn-sm btn-danger"><i class="bi bi-trash"></i></button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:if>

        <%-- TOTAL GÉNÉRAL --%>
        <div class="row justify-content-end mt-4">
            <div class="col-md-4">
                <div class="card shadow-sm">
                    <div class="card-body text-center">
                        <h5>Total à payer</h5>
                        <p class="fs-2 fw-bold text-primary">${sessionScope.cart.total} FCFA</p>
                        <a href="<c:url value='/checkout'/>" class="btn btn-success w-100 btn-lg">
                            Valider la commande
                        </a>
                    </div>
                </div>
            </div>
        </div>

    </c:otherwise>
</c:choose>

<%-- 2. Inclure le footer client --%>
<%@ include file="fragments/footer.jspf" %>