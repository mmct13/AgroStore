<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<%@ include file="fragments/header.jspf" %>

<h2>Modifier le produit : <c:out value="${product.name}"/></h2>
<hr>

<div class="row">
  <div class="col-md-8">

    <form method="POST" action="<c:url value='/admin/products/update'/>" enctype="multipart/form-data">

      <input type="hidden" name="id" value="${product.id}" />
      <input type="hidden" name="currentImagePath" value="${product.imagePath}" />

      <div class="mb-3">
        <label for="name" class="form-label">Nom du produit</label>
        <input type="text" class="form-control" id="name" name="name"
               value="<c:out value='${product.name}'/>" required>
      </div>

      <div class="mb-3">
        <label for="description" class="form-label">Description</label>
        <textarea class="form-control" id="description" name="description" rows="4"
        ><c:out value='${product.description}'/></textarea>
      </div>

      <div class="row">
        <div class="col-md-6 mb-3">
          <label for="price" class="form-label">Prix (FCFA)</label>
          <input type="number" step="0.01" class="form-control" id="price" name="price"
                 value="${product.price}" required>
        </div>

        <div class="col-md-6 mb-3">
          <label for="stock" class="form-label">Stock en rayon</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-boxes"></i></span>
            <input type="number" class="form-control" id="stock" name="stock" min="0"
                   value="${product.stock}" required>
          </div>
          <div class="form-text text-success">Augmentez ce chiffre pour réapprovisionner.</div>
        </div>
      </div>

      <div class="mb-3">
        <label for="imageFile" class="form-label">Changer la photo (Optionnel)</label>
        <div class="mb-2">
          <img src="${product.imagePath}" alt="Actuelle" style="height: 50px;" class="border rounded">
          <span class="text-muted small ms-2">Image actuelle</span>
        </div>
        <input class="form-control" type="file" id="imageFile" name="imageFile" accept="image/png, image/jpeg">
      </div>

      <div class="d-flex gap-2">
        <button type="submit" class="btn btn-primary">Mettre à jour</button>
        <a href="<c:url value='/admin/products'/>" class="btn btn-secondary">Annuler</a>
      </div>

    </form>
  </div>
</div>

<%@ include file="fragments/footer.jspf" %>