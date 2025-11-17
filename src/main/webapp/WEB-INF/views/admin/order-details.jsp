<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ include file="fragments/header.jspf" %>

<div class="d-flex justify-content-between align-items-center">
  <h2>Commande #${order.id}</h2>
  <a href="<c:url value='/admin/orders'/>" class="btn btn-outline-secondary">Retour</a>
</div>
<hr>

<div class="row">
  <div class="col-md-4">
    <div class="card mb-3">
      <div class="card-header bg-dark text-white">Infos Commande</div>
      <div class="card-body">
        <p><strong>Client :</strong> ${order.userEmail}</p>
        <p><strong>Date :</strong> ${order.orderDate}</p>
        <p><strong>Total :</strong> ${order.totalAmount} FCFA</p>
        <hr>

        <form action="<c:url value='/admin/orders/update-status'/>" method="POST">
          <input type="hidden" name="orderId" value="${order.id}">
          <label class="form-label"><strong>Statut actuel :</strong></label>
          <select name="status" class="form-select mb-2">
            <option value="EN_ATTENTE" ${order.status == 'EN_ATTENTE' ? 'selected' : ''}>EN ATTENTE</option>
            <option value="EXPEDIE" ${order.status == 'EXPEDIE' ? 'selected' : ''}>EXPÉDIÉ</option>
            <option value="LIVRE" ${order.status == 'LIVRE' ? 'selected' : ''}>LIVRÉ</option>
          </select>
          <button type="submit" class="btn btn-primary w-100">Mettre à jour</button>
        </form>
      </div>
    </div>
  </div>

  <div class="col-md-8">
    <div class="card">
      <div class="card-header">Contenu du colis</div>
      <ul class="list-group list-group-flush">
        <c:forEach var="item" items="${items}">
          <li class="list-group-item d-flex justify-content-between align-items-center">
            <div class="d-flex align-items-center">
              <img src="${item.productImage}" style="width: 50px; height: 50px; object-fit: cover;" class="me-3 rounded">
              <div>
                <h6 class="mb-0">${item.productName}</h6>
                <small class="text-muted">Prix unit: ${item.priceAtPurchase} FCFA</small>
              </div>
            </div>
            <span class="badge bg-secondary rounded-pill">x ${item.quantity}</span>
          </li>
        </c:forEach>
      </ul>
      <div class="card-footer text-end">
        <strong>Total: ${order.totalAmount} FCFA</strong>
      </div>
    </div>
  </div>
</div>

<%@ include file="fragments/footer.jspf" %>