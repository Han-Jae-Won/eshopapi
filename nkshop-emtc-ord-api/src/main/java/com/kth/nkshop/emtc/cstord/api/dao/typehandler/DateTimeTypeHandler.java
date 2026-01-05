package com.kth.nkshop.emtc.cstord.api.dao.typehandler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import org.joda.time.DateTime;

@MappedTypes(DateTime.class)
@MappedJdbcTypes({ JdbcType.TIMESTAMP, JdbcType.DATE, JdbcType.TIME })
public class DateTimeTypeHandler extends BaseTypeHandler<DateTime> {

	@Override
	public DateTime getNullableResult(ResultSet rs, String columnName)
			throws SQLException {
		return timestampToDateTime(rs.getTimestamp(columnName));
	}

	@Override
	public DateTime getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
		return timestampToDateTime(rs.getTimestamp(columnIndex));
	}

	@Override
	public DateTime getNullableResult(CallableStatement cs, int columnIndex)
			throws SQLException {
		return timestampToDateTime(cs.getTimestamp(columnIndex));
	}

	@Override
	public void setNonNullParameter(PreparedStatement ps, int i, DateTime dt, JdbcType jt)
			throws SQLException {
		ps.setTimestamp(i, new Timestamp(dt.getMillis()));
	}

	private DateTime timestampToDateTime(Timestamp timestamp) {
		if (timestamp == null) {
			return null;
		}
		else {
			return new DateTime(timestamp.getTime());
		}
	}
}
