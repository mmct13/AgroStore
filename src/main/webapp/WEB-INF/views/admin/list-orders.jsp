<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ include file="fragments/header.jspf" %>

<h2><i class="bi bi-truck"></i> Gestion des Commandes</h2>
<table class="table table-hover mt-3">
  <thead class="table-dark">
  <tr>
    <th>ID</th>
    <th>Date</th>
    <th>Client</th>
    <th>Total</th>
    <th>Statut</th>
    <th>Action</th>
  </tr>
  </thead>
  <tbody>
  <c:forEach var="o" items="${orders}">
    <tr>
      <td>#${o.id}</td>
      <td>${o.orderDate}</td>
      <td>${o.userEmail}</td>
      <td>${o.totalAmount} FCFA</td>
      <td>
        <c:choose>
          <c:when test="${o.status == 'LIVRE'}"><span class="badge bg-success">Livré</span></c:when>
          <c:when test="${o.status == 'EXPEDIE'}"><span class="badge bg-primary">Expédié</span></c:when>
          <c:otherwise><span class="badge bg-warning text-dark">En attente</span></c:otherwise>
        </c:choose>
      </td>
      <td>
        <a href="<c:url value='/admin/orders/details?id=${o.id}'/>" class="btn btn-sm btn-info text-white">
          <i class="bi bi-eye"></i> Détails
        </a>
      </td>
    </tr>
  </c:forEach>
  </tbody>
</table>
<%@ include file="fragments/footer.jspf" %>