
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

INSERT INTO usuario (
    id,
    login,
    senha,
    email,
    roles
)
VALUES (
           uuid_generate_v4(),
           'gerente',
           '$2a$12$rPAiDscJpYau/tFc1Ee9UOOImViT/k/bOAvw2ao5vbMHZqHvuvvzm',
           'gerente@gmail.com',
           ARRAY['GERENTE']::VARCHAR[]
       );

INSERT INTO client (
    id,
    client_id,
    client_secret,
    redirect_uri,
    scope
)
VALUES (
           uuid_generate_v4(),
           'client-prod',
           '$2a$12$QajQS8lOYFuwMLGdKDBii.QOu9jxqg8lDHhJ1CA6oVHnQ.ni7xPBK',
           'http://localhost:8080/authorized',
           'GERENTE'
       );
