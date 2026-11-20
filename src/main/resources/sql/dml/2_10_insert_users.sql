INSERT INTO users (name, email, password_hash, room_num, contact, description, salt,rating)
VALUES
('Admin','ADMIN@phystech.edu','$2a$12$ifFvElyKVTUeh0SuSGpPeevZXZ2wBV.hqhqjKQyXnRS1QEurDzxp6','404','@Admin','Admin','cOfUpsI',6752),
('Slava','slava@phystech.edu','$2a$12$Gge0/ttQK2o633VBlqhorep2ZBw5oDA.RdUuCLn6JTRSoF2KlORuK','409','@thirdpaladin','','KHnz5YE',3),
('Artem','artem@phystech.edu','$2a$12$.zgwn2H/OmFLDlXmvtgkjutu84FHCBco1nFvWtapijO1lE7G8hajm','414','@artemis_overheaven','','13ZzumG',3),
('Misha','misha@phystech.edu','$2a$12$nzgOgsocdxJNo5ZULrSnje8YugjTjVSbh5suZuP/5QRv0zzv71BnW','412','@FANT0Mo','','bAhjjgf',3),
('Dmitry','dmitry@phystech.edu','$2a$12$t.4kcbB.26EV92edgnnoWezJAGDOnTpFT74CohNslnoBt5SOOcnam','100','@DmitryBobryakov','','pfb2nLR',3);
UPDATE users
SET is_admin = true
WHERE id = 1;
