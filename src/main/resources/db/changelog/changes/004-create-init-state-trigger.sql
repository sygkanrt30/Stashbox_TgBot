CREATE OR REPLACE FUNCTION init_state()
    RETURNS TRIGGER AS
$$
BEGIN
    INSERT INTO action_state(user_id)
    VALUES (NEW.id)
    ON CONFLICT (user_id) DO NOTHING;
    RETURN NEW;
END;
$$ language plpgsql;

CREATE TRIGGER init_action_state_after_user_insert
    AFTER INSERT
    ON tg_user
    FOR EACH ROW
EXECUTE FUNCTION init_state();