<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%-- 1. Inclure le header client --%>
<%@ include file="fragments/header.jspf" %>

<div class="row">
  <div class="col-12">
    <h1 class="mb-4">Notre Catalogue</h1>
  </div>
</div>

<div class="row row-cols-1 row-cols-md-3 row-cols-lg-4 g-4">

  <c:forEach var="book" items="${bookList}">
    <div class="col">
      <div class="card h-100 shadow-sm">

        <img src="${book.imagePath}" class="card-img-top"
             alt="<c:out value='${book.title}'/>" style="height: 300px; object-fit: cover;">

        <div class="card-body">
          <h5 class="card-title"><c:out value="${book.title}"/></h5>

          <p class="card-subtitle mb-2 text-muted">
            Par : <c:out value="${book.author}"/>
          </p>

          <p class="card-text text-muted">
            <c:out value="${book.description}"/>
          </p>
        </div>

        <div class="card-footer bg-white border-0 p-3">
          <div class="d-flex justify-content-between align-items-center">
            <span class="fw-bold fs-5">${book.price} FCFA</span>

            <form action="<c:url value='/cart/add'/>" method="POST">
              <input type="hidden" name="bookId" value="${book.id}" />
              <button type="submit" class="btn btn-primary">
                <i class="bi bi-cart-plus"></i> Ajouter
              </button>
            </form>

          </div>
        </div>
      </div>
    </div>
  </c:forEach>

  <c:if test="${empty bookList}">
    <p>Aucun livre n'est disponible pour le moment.</p>
  </c:if>

</div>

<%-- 2. Inclure le footer client --%>
<%@ include file="fragments/footer.jspf" %>