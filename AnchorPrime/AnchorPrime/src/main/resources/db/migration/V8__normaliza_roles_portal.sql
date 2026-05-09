update usuarios set role = 'SUPPLIER_ADMIN' where role = 'ADMIN';
update usuarios set role = 'Fornecedor Beta' where role = 'OPERADOR';
update usuarios set role = 'Cliente Alpha' where role = 'CLIENTE';

update convites set role = 'SUPPLIER_ADMIN' where role = 'ADMIN';
update convites set role = 'Fornecedor Beta' where role = 'OPERADOR';
update convites set role = 'Cliente Alpha' where role = 'CLIENTE';



