package application;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class LottoDao {

    public int saveLotto(Lotto lotto) throws SQLException {

        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {

            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);

            String query = "INSERT INTO lotto_results(numbers) VALUES(?)";

            statement = connection.prepareStatement(
                    query, Statement.RETURN_GENERATED_KEYS);

            statement.setString(1, lotto.getNumbers().toString());

            statement.executeUpdate();

            connection.commit();

            resultSet = statement.getGeneratedKeys();

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }

        } catch (SQLException exception) {

            if (connection != null) {
                connection.rollback();
            }

        } finally {

            if (resultSet != null) {
                resultSet.close();
            }

            if (statement != null) {
                statement.close();
            }

            if (connection != null) {
                connection.close();
            }
        }

        return 0;
    }
}