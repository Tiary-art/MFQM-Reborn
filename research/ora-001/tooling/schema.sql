PRAGMA foreign_keys=ON;
CREATE TABLE file(path TEXT PRIMARY KEY, r0_id TEXT UNIQUE, kind TEXT, bytes INTEGER, sha256 TEXT);
CREATE TABLE class(owner TEXT PRIMARY KEY,r0_id TEXT UNIQUE,archive_path TEXT REFERENCES file,path_javap TEXT,path_cfr TEXT,major INTEGER,minor INTEGER,super TEXT,interfaces TEXT,flags INTEGER,attributes TEXT);
CREATE TABLE method(id TEXT PRIMARY KEY, r0_id TEXT UNIQUE, owner TEXT REFERENCES class,name TEXT,descriptor TEXT, generic_signature TEXT,parameters TEXT,returns TEXT,code_sha256 TEXT,code_bytes INTEGER,instructions INTEGER,access INTEGER,annotations TEXT,javap_line INTEGER,cfr_line INTEGER,decompile_status TEXT,decompile_difference TEXT,bytecode_check TEXT,mcp_alias TEXT,explanation_zh TEXT,semantic_status TEXT,dynamic_status TEXT,dynamic_reason TEXT,port_status TEXT,modern_paths TEXT,port_basis TEXT,unresolved TEXT);
CREATE TABLE reference(caller TEXT REFERENCES method,pc INTEGER,opcode TEXT,target_owner TEXT,target_name TEXT,descriptor TEXT,symbol TEXT,dependency TEXT,mcp_alias TEXT,world_access TEXT,entity_access TEXT,random_call INTEGER,network_or_client TEXT,PRIMARY KEY(caller,pc));
CREATE INDEX by_target ON reference(symbol);
CREATE TABLE type_use(owner TEXT REFERENCES class,method_id TEXT,pc INTEGER,type TEXT,dependency TEXT,kind TEXT);
CREATE TABLE branch(method_id TEXT REFERENCES method,pc INTEGER,opcode TEXT,outcome TEXT,target INTEGER,observed INTEGER DEFAULT 0,proof TEXT,PRIMARY KEY(method_id,pc,outcome));
CREATE TABLE handler(method_id TEXT REFERENCES method,start INTEGER,end_exclusive INTEGER,target INTEGER,catch_type TEXT);
CREATE TABLE feature(method_id TEXT REFERENCES method,pc INTEGER,opcode TEXT,kind TEXT);
CREATE TABLE system(id TEXT PRIMARY KEY,name_zh TEXT);
CREATE TABLE membership(method_id TEXT REFERENCES method,system_id TEXT REFERENCES system,basis TEXT,PRIMARY KEY(method_id,system_id));
CREATE TABLE article_link(method_id TEXT REFERENCES method,chapter TEXT,object_id TEXT,basis TEXT,edition_status TEXT);
CREATE TABLE issue(method_id TEXT REFERENCES method,kind TEXT,detail TEXT,locator TEXT);
CREATE TABLE dependency_condition(owner TEXT,method_id TEXT,pc INTEGER,literal TEXT,next_call TEXT,basis TEXT);
CREATE VIEW method_research AS SELECT m.*,c.path_javap,c.path_cfr,
 (SELECT group_concat(system_id) FROM membership WHERE method_id=m.id) systems,
 (SELECT count(DISTINCT pc) FROM branch WHERE method_id=m.id) branch_sites,
 (SELECT count(*) FROM branch WHERE method_id=m.id) branch_outcomes,
 (SELECT count(*) FROM branch WHERE method_id=m.id AND observed=1) verified_outcomes,
 (SELECT count(*) FROM branch WHERE method_id=m.id AND observed=0) unverified_outcomes
 FROM method m JOIN class c USING(owner);
CREATE INDEX branch_method ON branch(method_id,pc);
CREATE INDEX article_method ON article_link(method_id);
CREATE VIEW calls AS SELECT * FROM reference WHERE opcode LIKE 'invoke%';
CREATE VIEW callers AS SELECT m.id target_method,r.caller,r.pc,r.opcode FROM method m JOIN calls r ON r.symbol=m.id;
CREATE VIEW field_reads AS SELECT * FROM reference WHERE opcode IN ('getfield','getstatic');
CREATE VIEW field_writes AS SELECT * FROM reference WHERE opcode IN ('putfield','putstatic');
CREATE VIEW random_calls AS SELECT * FROM reference WHERE random_call=1;
CREATE VIEW world_operations AS SELECT * FROM reference WHERE world_access!='';
CREATE VIEW entity_operations AS SELECT * FROM reference WHERE entity_access!='';
CREATE VIEW side_network AS SELECT * FROM reference WHERE network_or_client!='';
CREATE TABLE source_check(method_id TEXT REFERENCES method,tool TEXT,path TEXT,line INTEGER,status TEXT,lexical_counts TEXT,warning TEXT,PRIMARY KEY(method_id,tool));
CREATE INDEX feature_method ON feature(method_id);
CREATE INDEX type_method ON type_use(method_id);
