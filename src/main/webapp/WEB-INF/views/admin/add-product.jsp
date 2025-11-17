<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<%-- Header Admin --%>
<%@ include file="fragments/header.jspf" %>

<h2>Ajouter un produit au Supermarché</h2>
<hr>

<div class="row">
    <div class="col-md-8">

        <form method="POST" action="<c:url value='/admin/products/create'/>" enctype="multipart/form-data">

            <div class="mb-3">
                <label for="name" class="form-label">Nom du produit</label>
                <input type="text" class="form-control" id="name" name="name" required>
            </div>

            <div class="mb-3">
                <label for="description" class="form-label">Description</label>
                <textarea class="form-control" id="description" name="description" rows="4"></textarea>
            </div>

            <div class="row">
                <div class="col-md-6 mb-3">
                    <label for="price" class="form-label">Prix (FCFA)</label>
                    <input type="number" step="0.01" class="form-control" id="price" name="price" required>
                </div>

                <div class="col-md-6 mb-3">
                    <label for="stock" class="form-label">Stock Initial</label>
                    <input type="number" class="form-control" id="stock" name="stock" min="0" value="10" required>
                    <div class="form-text">Quantité disponible en rayon.</div>
                </div>
            </div>

            <div class="mb-3">
                <label for="imageFile" class="form-label">Photo du produit</label>
                <input class="form-control" type="file" id="imageFile" name="imageFile" accept="image/png, image/jpeg" required>
            </div>

            <button type="submit" class="btn btn-success">Mettre en rayon</button>
            <a href="<c:url value='/admin/products'/>" class="btn btn-secondary">Annuler</a>

        </form>
    </div>
</div>

<%-- Footer Admin --%>
<%@ include file="fragments/footer.jspf" %>