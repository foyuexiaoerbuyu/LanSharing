package com.ramostear.model.music.utils;


import com.baomidou.mybatisplus.annotation.TableField;

import java.lang.reflect.Field;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.*;

/**
 * 数据库访问帮助类
 *
 * @author administrator
 */
public class JdbcHelper {

    /**
     * 数据库连接地址
     */
    private static String url;


    private static Connection conn = null;
    private static PreparedStatement preparedStatement = null;
    private static CallableStatement callableStatement = null;

    /**
     * 用于查询，返回结果集
     *
     * @param sql sql语句
     * @return 结果集
     * @throws SQLException
     */
    @SuppressWarnings("rawtypes")
    public static List<Map<String, Object>> query(String sql) throws SQLException {

        ResultSet rs = null;
        try {
            getPreparedStatement(sql);
            rs = preparedStatement.executeQuery();

            return resultToListMap(rs);
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
//            free(rs);
        }

    }

    /**
     * 用于带参数的查询，返回结果集
     *
     * @param sql       sql语句
     * @param paramters 参数集合
     * @return 结果集
     * @throws SQLException
     */
    @SuppressWarnings("rawtypes")
    public static List<Map<String, Object>> query(String sql, Object... paramters)
            throws SQLException {

        ResultSet rs = null;
        try {
            getPreparedStatement(sql);

            for (int i = 0; i < paramters.length; i++) {
                preparedStatement.setObject(i + 1, paramters[i]);
            }
            rs = preparedStatement.executeQuery();
            return resultToListMap(rs);
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            free(rs);
        }
    }

    /**
     * 返回单个结果的值，如count\min\max等等
     *
     * @param sql sql语句
     * @return 结果集
     * @throws SQLException
     */
    public static Object getSingle(String sql) throws SQLException {
        Object result = null;
        ResultSet rs = null;
        try {
            getPreparedStatement(sql);
            rs = preparedStatement.executeQuery();
            if (rs.next()) {
                result = rs.getObject(1);
            }
            return result;
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            free(rs);
        }

    }

    /**
     * 返回单个结果值，如count\min\max等
     *
     * @param sql       sql语句
     * @param paramters 参数列表
     * @return 结果
     * @throws SQLException
     */
    public static Object getSingle(String sql, Object... paramters)
            throws SQLException {
        Object result = null;
        ResultSet rs = null;
        try {
            getPreparedStatement(sql);

            for (int i = 0; i < paramters.length; i++) {
                preparedStatement.setObject(i + 1, paramters[i]);
            }
            rs = preparedStatement.executeQuery();
            if (rs.next()) {
                result = rs.getObject(1);
            }
            return result;
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            free(rs);
        }
    }

    /**
     * 用于增删改
     *
     * @param sql sql语句
     * @return 影响行数
     * @throws SQLException
     */
    public static int update(String sql) throws SQLException {

        try {
            getPreparedStatement(sql);

            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            free();
        }
    }

    /**
     * 用于增删改（带参数）
     *
     * @param sql       sql语句
     * @param paramters sql语句
     * @return 影响行数
     * @throws SQLException
     */
    public static int update(String sql, Object... paramters)
            throws SQLException {
        try {
            getPreparedStatement(sql);

            for (int i = 0; i < paramters.length; i++) {
                preparedStatement.setObject(i + 1, paramters[i]);
            }
            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            free();
        }
    }

    /**
     * 用户名
     */
    private static String userName;
    /**
     * 密码
     */
    private static String password;

    /**
     * 调用存储过程执行查询
     *
     * @param procedureSql 存储过程
     * @return
     * @throws SQLException
     */
    @SuppressWarnings("rawtypes")
    public static List<Map<String, Object>> callableQuery(String procedureSql) throws SQLException {
        ResultSet rs = null;
        try {
            getCallableStatement(procedureSql);
            rs = callableStatement.executeQuery();
            return resultToListMap(rs);
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            free(rs);
        }
    }

    /**
     * 调用存储过程（带参数）,执行查询
     *
     * @param procedureSql 存储过程
     * @param paramters    参数表
     * @return
     * @throws SQLException
     */
    @SuppressWarnings("rawtypes")
    public static List<Map<String, Object>> callableQuery(String procedureSql, Object... paramters)
            throws SQLException {
        ResultSet rs = null;
        try {
            getCallableStatement(procedureSql);

            for (int i = 0; i < paramters.length; i++) {
                callableStatement.setObject(i + 1, paramters[i]);
            }
            rs = callableStatement.executeQuery();
            return resultToListMap(rs);
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            free(rs);
        }
    }

    /**
     * 调用存储过程，查询单个值
     *
     * @param procedureSql
     * @return
     * @throws SQLException
     */
    public static Object callableGetSingle(String procedureSql)
            throws SQLException {
        Object result = null;
        ResultSet rs = null;
        try {
            getCallableStatement(procedureSql);
            rs = callableStatement.executeQuery();
            while (rs.next()) {
                result = rs.getObject(1);
            }
            return result;
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            free(rs);
        }
    }

    /**
     * 调用存储过程(带参数)，查询单个值
     *
     * @param procedureSql
     * @return
     * @throws SQLException
     */
    public static Object callableGetSingle(String procedureSql,
                                           Object... paramters) throws SQLException {
        Object result = null;
        ResultSet rs = null;
        try {
            getCallableStatement(procedureSql);

            for (int i = 0; i < paramters.length; i++) {
                callableStatement.setObject(i + 1, paramters[i]);
            }
            rs = callableStatement.executeQuery();
            while (rs.next()) {
                result = rs.getObject(1);
            }
            return result;
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            free(rs);
        }
    }

    public static Object callableWithParamters(String procedureSql)
            throws SQLException {
        try {
            getCallableStatement(procedureSql);
            callableStatement.registerOutParameter(0, Types.OTHER);
            callableStatement.execute();
            return callableStatement.getObject(0);

        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            free();
        }

    }

    /**
     * 调用存储过程，执行增删改
     *
     * @param procedureSql 存储过程
     * @return 影响行数
     * @throws SQLException
     */
    public static int callableUpdate(String procedureSql) throws SQLException {
        try {
            getCallableStatement(procedureSql);
            return callableStatement.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            free();
        }
    }

    /**
     * 调用存储过程（带参数），执行增删改
     *
     * @param procedureSql 存储过程
     * @param parameters
     * @return 影响行数
     * @throws SQLException
     */
    public static int callableUpdate(String procedureSql, Object... parameters)
            throws SQLException {
        try {
            getCallableStatement(procedureSql);
            for (int i = 0; i < parameters.length; i++) {
                callableStatement.setObject(i + 1, parameters[i]);
            }
            return callableStatement.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            free();
        }
    }

    private static String driver;

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<Map<String, Object>> resultToListMap(ResultSet rs) throws SQLException {
        List<Map<String, Object>> list = new ArrayList();
        while (rs.next()) {
            ResultSetMetaData md = rs.getMetaData();
            Map<String, Object> map = new HashMap();
            for (int i = 1; i < md.getColumnCount(); i++) {
                //下划线转驼峰
                map.put(underscoreToCamel(md.getColumnLabel(i)), rs.getObject(i));
            }
            list.add(map);
        }
        return list;
    }

    /**
     * 装载驱动
     */
    static {
        try {
//        String driver = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
            String driver = "com.mysql.cj.jdbc.Driver";
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * 插入值后返回主键值
     *
     * @param sql 插入sql语句
     * @return 返回结果
     * @throws Exception
     */
    public static Object insertWithReturnPrimeKey(String sql)
            throws SQLException {
        ResultSet rs = null;
        Object result = null;
        try {
            conn = getConnection();
            preparedStatement = conn.prepareStatement(sql,
                    PreparedStatement.RETURN_GENERATED_KEYS);
            preparedStatement.execute();
            rs = preparedStatement.getGeneratedKeys();
            if (rs.next()) {
                result = rs.getObject(1);
            }
            return result;
        } catch (SQLException e) {
            throw new SQLException(e);
        }
    }

    /**
     * 插入值后返回主键值
     *
     * @param sql       插入sql语句
     * @param paramters 参数列表
     * @return 返回结果
     * @throws SQLException
     */
    public static Object insertWithReturnPrimeKey(String sql,
                                                  Object... paramters) throws SQLException {
        ResultSet rs = null;
        Object result = null;
        try {
            conn = getConnection();
            preparedStatement = conn.prepareStatement(sql,
                    PreparedStatement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < paramters.length; i++) {
                preparedStatement.setObject(i + 1, paramters[i]);
            }
            preparedStatement.execute();
            rs = preparedStatement.getGeneratedKeys();
            if (rs.next()) {
                result = rs.getObject(1);
            }
            return result;
        } catch (SQLException e) {
            throw new SQLException(e);
        }

    }

    /**
     * 批量更新数据
     *
     * @param sqlList 一组sql
     * @return
     */
    public static int[] batchUpdate(List<String> sqlList) throws SQLException {

        int[] result = new int[]{};
        Statement statenent = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            statenent = conn.createStatement();
            for (String sql : sqlList) {
                statenent.addBatch(sql);
            }
            result = statenent.executeBatch();
            conn.commit();
            System.out.println("执行完毕");
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException e1) {
                // TODO Auto-generated catch block
                throw new ExceptionInInitializerError(e1);
            }
            throw new ExceptionInInitializerError(e);
        } finally {
            free(statenent, null);
        }
        return result;
    }

    /**
     * 释放资源
     */
    public static void free() {

        free(null);
    }

    /**
     * 获取PreparedStatement
     *
     * @param sql
     * @throws SQLException
     */
    private static void getPreparedStatement(String sql) throws SQLException {
        conn = getConnection();
        preparedStatement = conn.prepareStatement(sql);
    }

    /**
     * 获取CallableStatement
     *
     * @param procedureSql
     * @throws SQLException
     */
    private static void getCallableStatement(String procedureSql)
            throws SQLException {
        conn = getConnection();
        callableStatement = conn.prepareCall(procedureSql);
    }

    /**
     * 释放资源
     *
     * @param rs 结果集
     */
    public static void free(ResultSet rs) {
        free(conn, preparedStatement, rs);
    }

    /**
     * 释放资源
     *
     * @param statement
     * @param rs
     */
    public static void free(Statement statement, ResultSet rs) {
        free(conn, statement, rs);
    }

    public static void init(String url, String userName, String password) {
        JdbcHelper.url = url;
        JdbcHelper.userName = userName;
        JdbcHelper.password = password;
        try {
            getConnection();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 建立数据库连接
     *
     * @return
     * @throws SQLException
     */
    public static Connection getConnection() throws SQLException {
        if (url == null || userName == null || password == null) {
            throw new NullPointerException("url, userName, password 不能为空!!!");
        }
        if (conn == null) {
            conn = DriverManager.getConnection(url, userName, password);
        }
        return conn;
    }

    /**
     * 释放连接
     *
     * @param conn
     */
    private static void freeConnection(Connection conn) {
        try {
            conn.close();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * 释放statement
     *
     * @param statement
     */
    private static void freeStatement(Statement statement) {
        try {
            statement.close();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * 释放resultset
     *
     * @param rs
     */
    private static void freeResultSet(ResultSet rs) {
        try {
            rs.close();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     * 释放资源
     *
     * @param conn
     * @param statement
     * @param rs
     */
    public static void free(Connection conn, Statement statement, ResultSet rs) {
        if (rs != null) {
            freeResultSet(rs);
        }
        if (statement != null) {
            freeStatement(statement);
        }
        if (conn != null) {
            freeConnection(conn);
        }
    }


    /**
     * 配置了主键自增 不需要设置主键 否则存在的情况会报错
     * <p>
     * String url = "jdbc:mysql://localhost:3306/org_fiction?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
     * String userName = "root";
     * String passWord = "root";
     *
     * @throws Exception
     */
    public static <T> Long insert(T obj, String tableName) throws Exception {
        Long insertId = 0L;
        Class<?> clazz = obj.getClass();
        StringBuilder sql = new StringBuilder("insert into " + tableName + " (");
        StringBuilder sqlParams = new StringBuilder();

        Field[] fields = clazz.getDeclaredFields();
        for (int i = 0; i < fields.length; i++) {
            Field field = fields[i];
            TableField tableField = field.getAnnotation(TableField.class);
            if (tableField != null && !tableField.exist()) {
                continue;
            }
            field.setAccessible(true);
            if (i > 0) {
                sql.append(", ");
                sqlParams.append(", ");
            }
            String fieldName = field.getName();
            sql.append(camelToUnderscore(fieldName));
            sqlParams.append((field.get(obj) == null ? "null" : "'" + handlerField(field, obj) + "'"));
        }
//        for (Field field : fields) {
//            field.setAccessible(true);
//            // 判断是否是数据库字段
//            TableField tableField = field.getAnnotation(TableField.class);
//            if (tableField != null && !tableField.exist()) {
//                continue;
//            }
//            String fieldName = field.getName();
//            sql.append(camelToUnderscore(fieldName)).append(", ");
//            sqlParams.append((field.get(obj)==null?"null, ":"'"+field.get(obj)+"', "));
//        }
//        if (sqlParams.toString().endsWith(", ")) {
//            sqlParams.delete(sql.length() - 2, sql.length()).append(")");
//        }
//        sql.delete(sqlParams.length() - 2, sqlParams.length());
//        sqlParams.delete(sqlParams.length() - 2, sqlParams.length());
        sql.append(") values (");
        sql.append(sqlParams).append(")");
        System.out.println("fields = " + sql);

        try (PreparedStatement pstmt = getConnection().prepareStatement(sql.toString(), Statement.RETURN_GENERATED_KEYS)) {
//            for (int i = 1; i <= fields.length; i++) {
//                fields[i - 1].setAccessible(true);
//                Object value = fields[i - 1].get(obj);
//                pstmt.setObject(i, value);
//            }
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    insertId = rs.getLong(1);
                    System.out.println("New ID: " + insertId);
                } else {
                    System.out.println("No ID obtained.");
                }
            }
        }
        return insertId;
    }

    private static <T> Object handlerField(Field field, T obj) throws IllegalAccessException {

        // 获取字段的类型
        Class<?> fieldType = field.getType();

        // 判断字段类型是否是日期类型
        if (Date.class.isAssignableFrom(fieldType)) {
            // 是日期类型，可以进行相应处理
//            System.out.println("Field is a Date type");

            // 假设这里获取到了一个 Date 类型的字段值
            Date dateValue = (Date) field.get(obj);

            // 使用 SimpleDateFormat 格式化日期
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return dateFormat.format(dateValue);
        } else {
            // 不是日期类型，可以进行其他处理
//            System.out.println("Field is not a Date type");
        }
        return field.get(obj);
    }


    /**
     * 驼峰转下划线字符串
     *
     * @param str 驼峰字符串
     * @return 下划线字符串
     */
    public static String camelToUnderscore(String str) {
        StringBuilder result = new StringBuilder();

        if (str != null && !str.isEmpty()) {
            for (int i = 0; i < str.length(); i++) {
                char currentChar = str.charAt(i);

                if (Character.isUpperCase(currentChar)) {
                    result.append("_").append(Character.toLowerCase(currentChar));
                } else {
                    result.append(currentChar);
                }
            }
        }

        return result.toString();
    }

    /**
     * 下划线转驼峰字符串
     *
     * @param str 下划线字符串
     * @return 驼峰字符串
     */
    public static String underscoreToCamel(String str) {
        StringBuilder result = new StringBuilder();

        if (str != null && !str.isEmpty()) {
            boolean nextUpperCase = false;
            for (int i = 0; i < str.length(); i++) {
                char currentChar = str.charAt(i);

                if (currentChar == '_') {
                    nextUpperCase = true;
                } else {
                    if (nextUpperCase) {
                        result.append(Character.toUpperCase(currentChar));
                        nextUpperCase = false;
                    } else {
                        result.append(Character.toLowerCase(currentChar));
                    }
                }
            }
        }

        return result.toString();
    }


    /**
     * 将ResultSet转换为List对象
     *
     * @param rs        ResultSet对象
     * @param classType 类型对象的class
     * @return 包含ResultSet数据的List对象
     * @throws SQLException 如果处理ResultSet时发生SQL异常
     */
    public static <T> List<T> convertResultSetToList(ResultSet rs, Class<T> classType) throws SQLException {
        List<T> list = new ArrayList<>();

        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();

        while (rs.next()) {
            try {
                // 使用反射创建对象
                T obj = classType.getDeclaredConstructor().newInstance();

                // 设置对象的属性值
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnLabel(i);
                    Object columnValue = rs.getObject(i);

                    // 使用反射设置对象的属性值
                    Field field = classType.getDeclaredField(columnName);
                    field.setAccessible(true);
                    field.set(obj, columnValue);
                }

                list.add(obj);
            } catch (Exception e) {
                throw new SQLException("Failed to map ResultSet to object", e);
            }
        }

        return list;
    }
}