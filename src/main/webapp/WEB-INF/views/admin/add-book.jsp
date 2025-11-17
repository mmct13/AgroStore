<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%-- 1. Inclure le header --%>
<%@ include file="fragments/header.jspf" %>

<h2>Ajouter un nouveau livre</h2>
<hr>

<div class="row">
  <div class="col-md-8">

    <form method="POST" action="<c:url value='/admin/books/create'/>" enctype="multipart/form-data">

      <div class="mb-3">
        <label for="title" class="form-label">Titre</label>
        <input type="text" class="form-control" id="title" name="title" required>
      </div>

      <div class="mb-3">
        <label for="author" class="form-label">Auteur</label>
        <input type="text" class="form-control" id="author" name="author" required>
      </div>

      <div class="mb-3">
        <label for="description" class="form-label">Description</label>
        <textarea class="form-control" id="description" name="description" rows="5"></textarea>
      </div>

      <div class="mb-3">
        <label for="price" class="form-label">Prix (FCFA)</label>
        <input type="number" step="0.01" class="form-control" id="price" name="price" required>
      </div>

      <div class="mb-3">
        <label for="imageFile" class="form-label">Image de couverture</label>
        <input class="form-control" type="file" id="imageFile" name="imageFile" accept="image/png, image/jpeg" required>
      </div>

      <div class="mb-3">
        <label for="bookFile" class="form-label">Fichier E-Book (PDF, ePub)</label>
        <input class="form-control" type="file" id="bookFile" name="bookFile" accept=".pdf,.epub" required>
      </div>

      <button type="submit" class="btn btn-primary">Enregistrer le livre</button>
      <a href="<c:url value='/admin/books'/>" class="btn btn-secondary">Annuler</a>

    </form>
  </div>
</div>

<%-- 2. Inclure le footer --%>
<%@ include file="fragments/footer.jspf" %>