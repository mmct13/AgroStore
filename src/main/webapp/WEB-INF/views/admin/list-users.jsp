<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%-- 1. Inclure le header --%>
<%@ include file="fragments/header.jspf" %>


<div class="d-flex justify-content-between align-items-center mb-3">
  <h2>Gestion des Utilisateurs</h2>
</div>

<table class="table table-striped table-hover">
  <thead class="table-dark">
  <tr>
    <th scope="col">ID</th>
    <th scope="col">Email</th>
    <th scope="col">Rôle</th>
    <th scope="col">Inscrit le</th>
  </tr>
  </thead>
  <tbody>

  <%-- Boucle sur la liste 'userList' fournie par la Servlet --%>
  <c:forEach var="user" items="${userList}">
    <tr>
      <th scope="row">${user.id}</th>
      <td><c:out value="${user.email}"/></td>
      <td>
        <c:if test="${user.isAdmin()}">
          <span class="badge bg-danger">Admin</span>
        </c:if>
        <c:if test="${!user.isAdmin()}">
          <span class="badge bg-secondary">Client</span>
        </c:if>
      </td>
      <td>${user.createdAt}</td>
    </tr>
  </c:forEach>

  <c:if test="${empty userList}">
    <tr>
      <td colspan="4" class="text-center">Aucun utilisateur trouvé.</td>
    </tr>
  </c:if>

  </tbody>
</table>


<%-- 2. Inclure le footer --%>
<%@ include file="fragments/footer.jspf" %>