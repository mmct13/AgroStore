<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%-- 1. Inclure le header --%>
<%@ include file="fragments/header.jspf" %>

<h2>Modifier le livre : <c:out value="${book.title}"/></h2>
<hr>

<div class="row">
    <div class="col-md-8">

        <form method="POST" action="<c:url value='/admin/books/update'/>" enctype="multipart/form-data">

            <input type="hidden" name="bookId" value="${book.id}" />

            <div class="mb-3">
                <label for="title" class="form-label">Titre</label>
                <input type="text" class="form-control" id="title" name="title"
                       value="<c:out value='${book.title}'/>" required>
            </div>

            <div class="mb-3">
                <label for="author" class="form-label">Auteur</label>
                <input type="text" class="form-control" id="author" name="author"
                       value="<c:out value='${book.author}'/>" required>

            <div class="mb-3">
                <label for="description" class="form-label">Description</label>
                <textarea class="form-control" id="description" name="description" rows="5"
                ><c:out value='${book.description}'/></textarea>
            </div>

            <div class="mb-3">
                <label for="price" class="form-label">Prix (FCFA)</label>
                <input type="number" step="0.01" class="form-control" id="price" name="price"
                       value="${book.price}" required>
            </div>

            <hr>

            <div class="mb-3">
                <label for="imageFile" class="form-label">Changer l'image de couverture</label>
                <p class="text-muted small">Actuelle : ${book.imagePath}
                    <br/>(Laissez vide pour ne pas changer)
                </p>
                <input class="form-control" type="file" id="imageFile" name="imageFile" accept="image/png, image/jpeg">

                <input type="hidden" name="currentImagePath" value="${book.imagePath}" />
            </div>

            <div class="mb-3">
                <label for="bookFile" class="form-label">Changer le fichier E-Book</label>
                <p class="text-muted small">Actuel : ${book.filePath}
                    <br/>(Laissez vide pour ne pas changer)
                </p>
                <input class="form-control" type="file" id="bookFile" name="bookFile" accept=".pdf,.epub">

                <input type="hidden" name="currentFilePath" value="${book.filePath}" />
            </div>

            <button type="submit" class="btn btn-primary">Mettre à jour</button>
            <a href="<c:url value='/admin/books'/>" class="btn btn-secondary">Annuler</a>

        </form>
    </div>
</div>

<%-- 2. Inclure le footer --%>
<%@ include file="fragments/footer.jspf" %>