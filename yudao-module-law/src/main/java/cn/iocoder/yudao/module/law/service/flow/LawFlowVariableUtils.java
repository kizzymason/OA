package cn.iocoder.yudao.module.law.service.flow;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 流程变量工具类
 *
 * 负责流程变量的序列化，以及条件表达式的求值。
 *
 * @author 芋道源码
 */
@Slf4j
public class LawFlowVariableUtils {

    private static final ExpressionParser EXPRESSION_PARSER = new SpelExpressionParser();

    /**
     * 变量：业务金额。金额区间条件与表达式均可引用
     */
    public static final String VAR_AMOUNT = "amount";

    private LawFlowVariableUtils() {
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseVariables(String json) {
        if (StrUtil.isBlank(json)) {
            return new HashMap<>();
        }
        Map<String, Object> map = JsonUtils.parseObject(json, Map.class);
        return map == null ? new HashMap<>() : map;
    }

    public static String toJson(Map<String, Object> variables) {
        return MapUtil.isEmpty(variables) ? null : JsonUtils.toJsonString(variables);
    }

    public static Object getVariable(String json, String key) {
        return parseVariables(json).get(key);
    }

    /**
     * 求值条件表达式
     *
     * 表达式以 Spring EL 编写，变量通过 #name 引用，例如：#amount &gt; 10000 and #urgent == true。
     * 求值异常时返回 false，避免因表达式配置错误导致流程中断。
     *
     * @param expression 表达式
     * @param variables  流程变量
     * @return 求值结果
     */
    public static boolean evaluate(String expression, Map<String, Object> variables) {
        if (StrUtil.isBlank(expression)) {
            return true;
        }
        try {
            EvaluationContext context = new StandardEvaluationContext();
            if (MapUtil.isNotEmpty(variables)) {
                variables.forEach(context::setVariable);
            }
            Expression exp = EXPRESSION_PARSER.parseExpression(expression);
            Boolean result = exp.getValue(context, Boolean.class);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("[evaluate][表达式({}) 变量({}) 求值失败]", expression, variables, e);
            return false;
        }
    }

    /**
     * 判断金额是否落在区间 [min, max) 内
     *
     * @param amount 金额
     * @param min    下限（含），为空表示无下限
     * @param max    上限（不含），为空表示无上限
     * @return 是否命中
     */
    public static boolean inAmountRange(BigDecimal amount, BigDecimal min, BigDecimal max) {
        BigDecimal value = amount == null ? BigDecimal.ZERO : amount;
        if (min != null && value.compareTo(min) < 0) {
            return false;
        }
        return max == null || value.compareTo(max) < 0;
    }

}
