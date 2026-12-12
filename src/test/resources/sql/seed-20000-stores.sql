DELETE FROM tr_user_whitelist_store;
DELETE FROM mt_store;
DELETE FROM mt_branch;
DELETE FROM mt_province;

INSERT INTO mt_province (id, code, name, active, deleted, version)
VALUES (1001, 'P1', 'Province One', TRUE, FALSE, 0),
       (1002, 'P2', 'Province Two', TRUE, FALSE, 0);

INSERT INTO mt_branch (id, code, name, active, deleted, province_id, version)
VALUES (2001, 'B1', 'Branch One', TRUE, FALSE, 1001, 0),
       (2002, 'B2', 'Branch Two', TRUE, FALSE, 1002, 0);

INSERT INTO mt_store (code, name, active, deleted, branch_id, version)
SELECT 'ST-' || X,
       'Store ' || X,
       TRUE,
       FALSE,
       CASE WHEN MOD(X, 2) = 0 THEN 2001 ELSE 2002 END,
       0
FROM SYSTEM_RANGE(1, 20000);
