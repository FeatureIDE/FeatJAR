/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-formula.
 *
 * formula is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * formula is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with formula. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-formula> for further information.
 */
package de.featjar.composition;

import de.featjar.base.data.Result;
import de.featjar.base.io.format.ParseException;
import de.featjar.base.io.format.ParseProblem;
import de.featjar.formula.io.textual.ShortSymbols;
import de.featjar.formula.io.textual.Symbols;
import de.featjar.formula.structure.IExpression;
import de.featjar.formula.structure.IFormula;
import de.featjar.formula.structure.connective.And;
import de.featjar.formula.structure.connective.BiImplies;
import de.featjar.formula.structure.connective.Implies;
import de.featjar.formula.structure.connective.Not;
import de.featjar.formula.structure.connective.Or;
import de.featjar.formula.structure.predicate.Equals;
import de.featjar.formula.structure.predicate.GreaterEqual;
import de.featjar.formula.structure.predicate.GreaterThan;
import de.featjar.formula.structure.predicate.LessEqual;
import de.featjar.formula.structure.predicate.LessThan;
import de.featjar.formula.structure.predicate.Literal;
import de.featjar.formula.structure.term.ITerm;
import de.featjar.formula.structure.term.value.Constant;
import de.featjar.formula.structure.term.value.Variable;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses expressions.
 *
 * @author Sebastian Krieter
 */
public class ExpressionParser {

    private static enum TokenClass {
        OPERATOR,
        QUOTED_IDENTIFIER,
        IDENTIFIER,
        NUMBER,
        OPEN,
        CLOSE,
        EXPRESSION
    }

    private static record Token(TokenClass type, Object value, int lineNumber, int position) {
        @Override
        public String toString() {
            return type + ": " + value;
        }
    }

    private static final char QUOTE = '\"';
    private static final char PARENTHESIS_OPEN = '(';
    private static final char PARENTHESIS_CLOSE = ')';

    private Symbols symbols = ShortSymbols.INSTANCE;

    public Symbols getSymbols() {
        return symbols;
    }

    public void setSymbols(Symbols symbols) {
        this.symbols = symbols;
    }

    public Result<IExpression> parse(String formulaString) {
        if (formulaString == null) {
            return Result.empty(new ParseProblem(new ParseException("empty string", 0), 0));
        }
        try {
            return Result.of(parseExpression(formulaString));
        } catch (final ParseException e) {
            return Result.empty(new ParseProblem(e, 0));
        }
    }

    private IExpression parseExpression(String formulaString) throws ParseException {
        LinkedList<LinkedList<Token>> stack = new LinkedList<>();
        stack.push(new LinkedList<>());
        Token lastOpen = null;

        for (Token currentToken : tokenize(formulaString)) {
            switch (currentToken.type) {
                case CLOSE:
                    if (stack.size() <= 1) {
                        throw new ParseException(
                                "Closing parenthesis has no match.", currentToken.lineNumber, currentToken.position);
                    }
                    Token subExpression = new Token(
                            TokenClass.EXPRESSION,
                            parseSubExpression(stack.pop(), lastOpen.position),
                            lastOpen.lineNumber,
                            lastOpen.position);
                    LinkedList<Token> l = stack.peek();
                    l.add(subExpression);
                    break;
                case OPEN:
                    lastOpen = currentToken;
                    stack.push(new LinkedList<>());
                    break;
                default:
                    stack.peek().add(currentToken);
                    break;
            }
        }
        int size = stack.size();
        if (size > 1) {
            throw new ParseException("Open parenthesis has no match.", lastOpen.lineNumber, lastOpen.position);
        } else if (size == 0) {
            throw new IllegalStateException();
        }
        return parseSubExpression(stack.pop(), 0);
    }

    private IExpression parseSubExpression(List<Token> tokenList, int position) throws ParseException {
        IExpression expression = parseSubExpression(tokenList.listIterator());
        if (expression == null) {
            throw new ParseException("Missing condition.", 1, position);
        }
        return expression;
    }

    private IExpression parseSubExpression(ListIterator<Token> iterator) throws ParseException {
        IExpression expression = null;
        while (iterator.hasNext()) {
            Token token = iterator.next();
            expression = switch (token.type) {
                case QUOTED_IDENTIFIER, IDENTIFIER -> new Literal((String) token.value);
                case NUMBER -> new Constant(token.value);
                case EXPRESSION -> parserExpression(expression, token);
                case OPERATOR -> parserOperation(iterator, expression, token);
                default -> throw new IllegalStateException(String.valueOf(token.type));
            };
        }
        return expression;
    }

    private IExpression parserExpression(IExpression expression, Token token) throws ParseException {
        checkNoOperandBefore(expression, token);
        return (IExpression) token.value;
    }

    @SuppressWarnings("unchecked")
    private IExpression parserOperation(ListIterator<Token> iterator, IExpression expression, Token token)
            throws ParseException {
        Class<? extends IExpression> value = (Class<? extends IExpression>) token.value;
        if (value == Literal.class || value == Not.class) {
            checkNoOperandBefore(expression, token);
            return unaryOperand(token, iterator);
        } else if (value == And.class) {
            return new And(leftOperand(expression, token), rightOperand(token, iterator));
        } else if (value == Or.class) {
            return new Or(leftOperand(expression, token), rightOperand(token, iterator));
        } else if (value == Implies.class) {
            return new Implies(leftOperand(expression, token), rightOperand(token, iterator));
        } else if (value == BiImplies.class) {
            return new BiImplies(leftOperand(expression, token), rightOperand(token, iterator));
        } else if (value == GreaterThan.class) {
            return new GreaterThan(leftTerm(expression, token), rightTerm(token, iterator));
        } else if (value == LessThan.class) {
            return new LessThan(leftTerm(expression, token), rightTerm(token, iterator));
        } else if (value == GreaterEqual.class) {
            return new GreaterEqual(leftTerm(expression, token), rightTerm(token, iterator));
        } else if (value == LessEqual.class) {
            return new LessEqual(leftTerm(expression, token), rightTerm(token, iterator));
        } else if (value == Equals.class) {
            return new Equals(leftTerm(expression, token), rightTerm(token, iterator));
        } else {
            throw new ParseException(
                    String.format("Unsupported operator '%s'.", text(token)), token.lineNumber, token.position);
        }
    }

    private void checkNoOperandBefore(IExpression expression, Token token) throws ParseException {
        if (expression != null) {
            throw new ParseException(
                    String.format("Unexpected '%s', expected an operator.", text(token)),
                    token.lineNumber,
                    token.position);
        }
    }

    private IFormula leftOperand(IExpression expression, Token operator) throws ParseException {
        if (!(expression instanceof IFormula)) {
            throw missingOperand(operator);
        }
        return (IFormula) expression;
    }

    private IFormula rightOperand(Token operator, ListIterator<Token> iterator) throws ParseException {
        IExpression right = iterator.hasNext() ? parseSubExpression(iterator) : null;
        if (!(right instanceof IFormula)) {
            throw missingOperand(operator);
        }
        return (IFormula) right;
    }

    private IExpression unaryOperand(Token operator, ListIterator<Token> iterator) throws ParseException {
        IExpression operand = iterator.hasNext() ? parseSubExpression(iterator) : null;
        if (!(operand instanceof IFormula)) {
            throw missingOperand(operator);
        }
        return operator.value == Not.class ? new Not((IFormula) operand) : operand;
    }

    private ITerm leftTerm(IExpression expression, Token operator) throws ParseException {
        return toTerm(expression, operator);
    }

    private ITerm rightTerm(Token operator, ListIterator<Token> iterator) throws ParseException {
        IExpression right = iterator.hasNext() ? parseSubExpression(iterator) : null;

        if (right == null) {
            throw missingOperand(operator);
        }

        return toTerm(right, operator);
    }

    private ITerm toTerm(IExpression expression, Token operator) throws ParseException {
        return switch (expression) {
            case Constant constant ->
                (constant.getValue() instanceof Integer value) ? new Constant(value.longValue()) : constant;
            case Literal literal -> new Variable(literal.getVariable().getName(), Long.class);
            case Variable variable -> variable;
            case ITerm term -> term;
            default -> throw missingOperand(operator);
        };
    }

    private ParseException missingOperand(Token operator) {
        return new ParseException(
                String.format("Missing operand for '%s'.", text(operator)), operator.lineNumber, operator.position);
    }

    @SuppressWarnings("unchecked")
    private String text(Token token) {
        return switch (token.type) {
            case OPERATOR ->
                symbols.getSymbolResult((Class<? extends IExpression>) token.value)
                        .orElse(String.valueOf(token.value));
            case EXPRESSION -> String.valueOf(PARENTHESIS_OPEN);
            default -> String.valueOf(token.value);
        };
    }

    private List<Token> tokenize(String expression) {
        final ArrayList<Token> tokens = new ArrayList<>();
        final StringBuilder tokenBuilder = new StringBuilder();
        boolean quoted = false;
        int lineNumber = 1;

        final char[] chars = expression.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            final char curChar = chars[i];
            if (quoted) {
                switch (curChar) {
                    case QUOTE:
                        if (tokenBuilder.length() != 0) {
                            tokens.add(new Token(TokenClass.QUOTED_IDENTIFIER, tokenBuilder.toString(), lineNumber, i));
                            tokenBuilder.delete(0, tokenBuilder.length());
                        }
                        quoted = !quoted;
                        break;
                    default:
                        tokenBuilder.append(curChar);
                }
            }
            switch (curChar) {
                case QUOTE:
                    addToken(tokens, tokenBuilder, lineNumber, i);
                    quoted = !quoted;
                    break;
                case '\n':
                    lineNumber++;
                case ' ':
                case '\t':
                case '\r':
                    addToken(tokens, tokenBuilder, lineNumber, i);
                    break;
                case PARENTHESIS_OPEN:
                    addToken(tokens, tokenBuilder, lineNumber, i);
                    tokens.add(new Token(TokenClass.OPEN, String.valueOf(PARENTHESIS_OPEN), lineNumber, i));
                    break;
                case PARENTHESIS_CLOSE:
                    addToken(tokens, tokenBuilder, lineNumber, i);
                    tokens.add(new Token(TokenClass.CLOSE, String.valueOf(PARENTHESIS_CLOSE), lineNumber, i));
                    break;
                default:
                    tokenBuilder.append(curChar);
            }
        }
        addToken(tokens, tokenBuilder, lineNumber, chars.length);
        return tokens;
    }

    private void addToken(final List<Token> tokens, final StringBuilder tokenBuilder, int lineNumber, int position) {
        if (tokenBuilder.length() != 0) {
            String tokenString = tokenBuilder.toString();
            tokenBuilder.delete(0, tokenBuilder.length());
            int startPosition = position - tokenString.length();

            if (Pattern.compile("(-)?[0-9]+").matcher(tokenString).matches()) {
                tokens.add(new Token(TokenClass.NUMBER, Integer.parseInt(tokenString), lineNumber, startPosition));
            } else {
                Matcher matcher = Pattern.compile("\\w+").matcher(tokenString);
                int startIndex = 0;
                while (matcher.find()) {
                    if (matcher.start() > startIndex) {
                        createToken(
                                tokens,
                                lineNumber,
                                startPosition + startIndex,
                                tokenString.substring(startIndex, matcher.start()));
                    }
                    createToken(tokens, lineNumber, startPosition + matcher.start(), matcher.group());
                    startIndex = matcher.end();
                }
                if (startIndex < tokenString.length()) {
                    createToken(tokens, lineNumber, startPosition + startIndex, tokenString.substring(startIndex));
                }
            }
        }
    }

    private void createToken(final List<Token> tokens, int lineNumber, int position, String tokenString) {
        if (tokenString.isEmpty()) {
            return;
        }
        Result<Class<? extends IExpression>> parseSymbol = symbols.parseSymbol(tokenString);
        tokens.add(
                parseSymbol.isPresent()
                        ? new Token(TokenClass.OPERATOR, parseSymbol.get(), lineNumber, position)
                        : new Token(TokenClass.IDENTIFIER, tokenString, lineNumber, position));
    }
}
